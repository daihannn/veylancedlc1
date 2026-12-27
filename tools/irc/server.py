import asyncio
import json
import os
import re
import ssl
import time
from collections import deque

users = {}
profiles = {}
history = deque(maxlen=60)
sequence = time.time_ns() // 1000

async def reply(writer, data):
    writer.write(json.dumps(data, ensure_ascii=False).encode() + b'\n')
    await asyncio.wait_for(writer.drain(), 5)

async def handle(reader, writer):
    global sequence
    name = None
    pending = deque(maxlen=128)
    last = 0
    try:
        while raw := await asyncio.wait_for(reader.readline(), 15):
            req = json.loads(raw.decode())
            if not isinstance(req, dict):
                break
            error = ''
            if name is None:
                nick = req.get('nick')
                if not isinstance(nick, str) or not re.fullmatch(r'[\w.-]{1,32}', nick):
                    await reply(writer, dict(error='Недопустимый ник'))
                    break
                if len(users) >= 256 or nick.lower() in users:
                    await reply(writer, dict(error='Ник занят или сервер заполнен'))
                    break
                name = nick
                users[name.lower()] = (name, pending)
                pending.extend(history)
            elif 'text' in req:
                text = req['text']
                channel = req.get('channel')
                peer = req.get('to', '')
                if not isinstance(text, str) or not isinstance(peer, str):
                    break
                if not 1 <= len(text.strip()) <= 512 or not text.isprintable() or '§' in text:
                    error = 'Нужно от 1 до 512 печатных символов'
                elif time.monotonic() - last < 0.5:
                    error = 'Слишком часто'
                else:
                    last = time.monotonic()
                    sequence += 1
                    event = dict(id=sequence, sender=name, at=int(time.time()*1000), text=text.strip())
                    if channel in ('global', 'ru', 'trade'):
                        event['channel'] = channel
                        history.append(event)
                        for _, queue in users.values():
                            queue.append(event)
                    elif channel == 'dm' and peer.lower() in users:
                        dest, queue = users[peer.lower()]
                        queue.append(dict(event, channel='dm', to=dest))
                    else:
                        error = 'Канал или получатель недоступен'
            info = req.get('profile')
            if isinstance(info, dict):
                place = info.get('place')
                total, session = info.get('total'), info.get('session')
                if (type(total) is int and type(session) is int and 0 <= session <= total <= 3155760000
                        and isinstance(place, str) and len(place) <= 64 and place.isprintable() and '§' not in place):
                    profiles[name] = dict(place=place, total=total, session=session)
            data = dict(users=[n for n, _ in users.values()], events=list(pending), error=error, profiles=profiles)
            pending.clear()
            await reply(writer, data)
    except (TimeoutError, ConnectionError, ValueError, RecursionError, ssl.SSLError):
        pass
    finally:
        if name:
            profiles.pop(name, None)
            users.pop(name.lower(), None)
        writer.close()

async def main():
    tls = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    tls.load_cert_chain('cert.pem', os.path.join(os.environ['CREDENTIALS_DIRECTORY'], 'key.pem'))
    async with await asyncio.start_server(handle, '0.0.0.0', 8443, ssl=tls,
                                          ssl_handshake_timeout=5, limit=8192) as server:
        await server.serve_forever()

asyncio.run(main())
