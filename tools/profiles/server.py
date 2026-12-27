import asyncio
import hashlib
import json
import os
import re
import secrets
import sqlite3
import ssl
import time

db = sqlite3.connect(os.path.join(os.environ['STATE_DIRECTORY'], 'profiles.sqlite'))
db.execute('CREATE TABLE IF NOT EXISTS profiles (code TEXT PRIMARY KEY, owner TEXT, name TEXT, data TEXT, created INTEGER, downloads INTEGER, UNIQUE(owner,name))')
db.execute('PRAGMA max_page_count=65536')
slots = asyncio.Semaphore(48)

def exchange(msg):
    if not isinstance(msg, dict):
        return {'error':'Invalid request'}
    op = msg.get('op')
    code = msg.get('code')
    if op == 'get':
        if not isinstance(code, str) or not re.fullmatch(r'VEY-[A-F0-9]{16}', code):
            return {'error':'Неверный код VDS'}
        row = db.execute('SELECT name,data FROM profiles WHERE code=?',(code,)).fetchone()
        if row is None:
            return {'error':'Код не найден или удалён'}
        db.execute('UPDATE profiles SET downloads=downloads+1 WHERE code=?',(code,))
        return dict(name=row[0],data=row[1])
    token = msg.get('owner')
    if not isinstance(token, str) or not re.fullmatch('[0-9a-f]{64}',token):
        return {'error':'Invalid owner'}
    owner = hashlib.sha256(token.encode()).hexdigest()
    if op == 'list':
        rows = db.execute('SELECT code,name,created,downloads FROM profiles WHERE owner=? ORDER BY created DESC LIMIT 64',(owner,))
        return dict(items=[dict(code=c,name=n,created=t,downloads=d) for c,n,t,d in rows])
    if op == 'delete' and isinstance(code,str):
        if db.execute('DELETE FROM profiles WHERE code=? AND owner=?',(code,owner)).rowcount:
            return {'ok':True}
        return {'error':'Удаление недоступно'}
    if op != 'put':
        return {'error':'Invalid action'}
    name, data = msg.get('name'), msg.get('data')
    if not isinstance(name,str) or not re.fullmatch(r'[\w -]{1,24}',name):
        return {'error':'Недопустимое имя'}
    if not isinstance(data,str) or len(data.encode()) > 262144 or not re.search(r'(?m)^profile\.version=2\r?$',data):
        return {'error':'Нужен профиль версии 2 до 256 КБ'}
    old = db.execute('SELECT code FROM profiles WHERE owner=? AND name=?',(owner,name)).fetchone()
    if old is None and db.execute('SELECT count(*) FROM profiles WHERE owner=?',(owner,)).fetchone()[0]>=64:
        return {'error':'Лимит 64 профиля'}
    code = old[0] if old else 'VEY-'+secrets.token_hex(8).upper()
    db.execute('INSERT INTO profiles VALUES(?,?,?,?,?,0) ON CONFLICT(owner,name) DO UPDATE SET data=excluded.data,created=excluded.created',
               (code,owner,name,data,int(time.time()*1000)))
    return dict(code=code)

async def handle(reader,writer):
    try:
        if slots.locked():
            return
        async with slots:
            raw = await asyncio.wait_for(reader.readline(),10)
            with db:
                result = exchange(json.loads(raw.decode()))
            writer.write(json.dumps(result,ensure_ascii=False).encode()+b'\n')
            await asyncio.wait_for(writer.drain(),8)
    except (ValueError, RecursionError, TimeoutError, ConnectionError, ssl.SSLError, sqlite3.Error):
        pass
    finally:
        writer.close()

async def main():
    tls = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    tls.load_cert_chain('/opt/veylance-chat/cert.pem',os.path.join(os.environ['CREDENTIALS_DIRECTORY'],'key.pem'))
    async with await asyncio.start_server(handle,'0.0.0.0',8445,ssl=tls,limit=800000,ssl_handshake_timeout=5) as server:
        await server.serve_forever()

asyncio.run(main())
