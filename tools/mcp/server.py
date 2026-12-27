"""Local Veylance MCP, stdio by default. No script execution or overwrites."""
import argparse
import json
from pathlib import Path
import re
import sys
import threading
import time
import uuid

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'build/lua-mcp-deps'))
from mcp.server.fastmcp import FastMCP

mcp = FastMCP('Veylance', host='127.0.0.1', port=8765, stateless_http=True, json_response=True)
base = ROOT / 'run/.cache/data'
lock = threading.Lock()

def folder(name):
    directory = base / name
    if directory.resolve() != directory.absolute():
        raise ValueError('Links are not allowed')
    directory.mkdir(parents=True, exist_ok=True)
    return directory

def script(name):
    if not re.fullmatch(r'[\w -]{1,64}\.lua', name) or Path(name).is_reserved():
        raise ValueError('Use a plain filename ending in .lua')
    p = folder('veylance-scripts') / name
    if p.is_symlink() or (p.exists() and p.stat().st_nlink != 1):
        raise ValueError('Links are not allowed')
    return p

@mcp.tool()
def list_scripts() -> list[str]:
    """List local Lua scripts in the Minecraft client."""
    return sorted(p.name for p in folder('veylance-scripts').glob('*.lua')
                  if p.is_file() and not p.is_symlink())[:500]

@mcp.tool()
def read_script(name: str) -> str:
    """Read a UTF-8 Lua file, at most 256 KiB."""
    with script(name).open('rb') as f:
        data = f.read(262145)
    if len(data) > 262144:
        raise ValueError('Script exceeds 256 KiB')
    return data.decode('utf-8-sig')

@mcp.tool()
def create_script(name: str, source: str) -> str:
    """Create a new local Lua script. Does not overwrite, enable or run scripts."""
    data = source.encode('utf-8')
    if not source.strip() or len(data) > 262144 or b'\0' in data:
        raise ValueError('Invalid Lua source size or encoding')
    with script(name).open('xb') as f:
        f.write(data)
    return 'Created ' + name

def snapshot():
    with lock:
        d = folder('veylance-mcp')
        ident = uuid.uuid4().hex
        req = d / 'request'
        tmp = d / (ident + '.tmp')
        with tmp.open('x') as f:
            f.write(ident)
        tmp.replace(req)
        try:
            for _ in range(50):
                time.sleep(.1)
                p = d / 'state.json'
                if p.is_file() and not p.is_symlink() and p.stat().st_size <= 65536:
                    state = json.loads(p.read_text('utf-8'))
                    if state.pop('id', None) == ident:
                        p.unlink(missing_ok=True)
                        return state
            raise RuntimeError('No live response. Start the MCP-enabled Veylance build.')
        finally:
            if req.exists() and not req.is_symlink() and req.read_text() == ident:
                req.unlink(missing_ok=True)

@mcp.tool()
def player_status() -> dict:
    """Get current position, dimension, HP, armor and selected slot from the live client."""
    state = snapshot()
    state.pop('inventory', None)
    return state

@mcp.tool()
def inventory() -> list[dict]:
    """Read current nonempty inventory slots, item names and counts."""
    return snapshot().get('inventory', [])

if __name__ == '__main__':
    args = argparse.ArgumentParser()
    args.add_argument('--http', action='store_true')
    mcp.run(transport='streamable-http' if args.parse_args().http else 'stdio')
