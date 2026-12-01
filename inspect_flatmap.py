path = 'src/ecowarrior/view/IsometricRenderer.java'
with open(path, 'r', encoding='utf-8', newline='') as f:
    lines = f.readlines()

# Find the flatWorldToScreen method
for i, line in enumerate(lines):
    if 'flatWorldToScreen' in line and '(' in line:
        # Found the method start
        # The method spans from i to i+14 (method body)
        # Let's find the method end
        for j in range(i, len(lines)):
            if 'return new Point2D.Double(sx, sy);' in lines[j]:
                method_end = j + 1
                break
        break

print("Method found at lines", i+1, "to", method_end)
for k in range(i, method_end):
    print(f"{k+1}: {repr(lines[k])}")
