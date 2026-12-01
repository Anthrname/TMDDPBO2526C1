path = 'src/ecowarrior/view/IsometricRenderer.java'
with open(path, 'r', encoding='utf-8', newline='') as f:
    content = f.read()

# Normalize line endings to '\n' for easier matching
src = content.replace('\r\n', '\n')

old = """        double cx = ORIGIN_X;

        double cy = ORIGIN_Y + GRID_CENTER * FLAT_TILE;

        double sx = cx + (wx - GRID_CENTER) * FLAT_TILE;

        double sy = cy + (GRID_CENTER - wy) * FLAT_TILE;"""

new = """        double sx = ORIGIN_X + (wx - GRID_CENTER) * FLAT_TILE;

        double sy = ORIGIN_Y + (wy - GRID_CENTER) * FLAT_TILE;"""

assert old in src, "OLD pattern not found"
src = src.replace(old, new, 1)

# Restore original line endings
src = src.replace('\n', '\r\n')

with open(path, 'w', encoding='utf-8', newline='\r\n') as f:
    f.write(src)
print("FIXED flatWorldToScreen formula")
