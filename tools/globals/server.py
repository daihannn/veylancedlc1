import asyncio
import json
import math
import os
import re
import ssl
import time

rooms = {}
clients = 0

def valid(point):
    if not isinstance(point, list) or len(point) != 3:
        return False
    return all(type(x) in (float, int) and abs(x) <= bound and math.isfinite(x)
               for x, bound in zip(point, (30000000, 4096, 30000000)))

def exchange(msg):
    name, code, dim, token = (msg.get(k) for k in ('name', 'code', 'dimension', 'token'))
    if not all(isinstance(x, str) for x in (name, code, dim, token)):
        return None
    if not (re.fullmatch(r'[\w.-]{1,32}', name) and re.fullmatch(r'[a-zA-Z0-9_-]{6,32}', code)
            and re.fullmatch(r'[a-z0-9_.:/-]{1,128}', dim) and re.fullmatch(r'[0-9a-f-]{36}', token)):
        return None
    point = msg.get('point')
    target = msg.get('target', '')
    anarchy = msg.get('anarchy', -1)
    if type(anarchy) is not int or not -1 <= anarchy <= 999999:
        return None
    if not isinstance(target, str) or not re.fullmatch(r'[\w.-]{0,32}', target):
        return None
    if point is not None and not valid(point):
        return None
    state = msg.get('state')
    if state is not None:
        if not isinstance(state, dict) or not valid(state.get('position')):
            return None
        limits = {'hp': (0, 4096), 'maximum': (1, 4096), 'armor': (0, 1024),
                  'height': (0.1, 8), 'width': (0.1, 8)}
        if any(type(state.get(k)) not in (int, float) or not low <= state[k] <= high
               for k, (low, high) in limits.items()):
            return None
        if state.get('action') not in ('idle','move','run','crouch','water','fly','eat',
                                        'drink','block','aim','use','hit','hurt','dead'):
            return None
        state = {k: state[k] for k in (*limits, 'position', 'action')}
    now = time.monotonic()
    key = code, dim
    if len(rooms) >= 256 and key not in rooms:
        return dict(error='occupied')
    room = rooms.setdefault(key, {})
    who = name.casefold()
    user = room.get(who)
    if user is None:
        if len(room) >= 24:
            return dict(error='occupied')
        user = room[who] = dict(name=name, token=token, end=0)
    if user['token'] != token:
        return dict(error='occupied')
    user.update(seen=now, state=state, anarchy=anarchy)
    if point is not None and now >= user['end'] - 5.55:
        user.update(point=point, end=now+6, target=target, marked_on=anarchy)
    marks, peers = [], []
    for other, record in room.items():
        ttl = int((record['end']-now)*1000)
        if ttl > 0:
            marks.append(dict(name=record['name'], point=record['point'], ttl=ttl,
                              target=record['target'], anarchy=record['marked_on']))
        live = int((record['seen']+2-now)*1000)
        if other != who and record['state'] and live > 0:
            peers.append(dict(name=record['name'], state=record['state'], ttl=live, anarchy=record['anarchy']))
    return dict(marks=marks, peers=peers, online=len(room))

async def cleanup():
    while True:
        await asyncio.sleep(1)
        now = time.monotonic()
        for key, room in list(rooms.items()):
            for name, record in list(room.items()):
                if now - record['seen'] > 4:
                    del room[name]
            if not room:
                del rooms[key]

async def handle(reader, writer):
    global clients
    if clients >= 256:
        writer.close()
        return
    clients += 1
    try:
        raw = await asyncio.wait_for(reader.readline(), 4)
        msg = json.loads(raw.decode())
        data = exchange(msg) if isinstance(msg, dict) else None
        if data:
            writer.write(json.dumps(data).encode() + b'\n')
            await asyncio.wait_for(writer.drain(), 4)
    except (TimeoutError, ConnectionError, ValueError, RecursionError, ssl.SSLError):
        pass
    finally:
        clients -= 1
        writer.close()

async def main():
    cleaner = asyncio.create_task(cleanup())
    tls = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    tls.load_cert_chain('/opt/veylance-chat/cert.pem', os.path.join(os.environ['CREDENTIALS_DIRECTORY'], 'key.pem'))
    async with await asyncio.start_server(handle, '0.0.0.0', 8444, ssl=tls,
                                          ssl_handshake_timeout=5, limit=2048) as server:
        await server.serve_forever()

asyncio.run(main())
