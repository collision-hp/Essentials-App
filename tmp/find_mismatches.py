def find_braces_mismatch(filepath):
    with open(filepath, 'r') as f:
        lines = f.readlines()

    stack = []
    for line_num, line in enumerate(lines, 1):
        # We need to ignore braces in comments and strings
        # Simple parser to remove strings and comments
        cleaned = ""
        in_string = False
        in_char = False
        escaped = False
        in_line_comment = False
        in_block_comment = False
        
        i = 0
        while i < len(line):
            char = line[i]
            if in_line_comment:
                break
            elif in_block_comment:
                if i + 1 < len(line) and char == '*' and line[i+1] == '/':
                    in_block_comment = False
                    i += 1
            elif in_string:
                if escaped:
                    escaped = False
                elif char == '\\':
                    escaped = True
                elif char == '"':
                    in_string = False
            elif in_char:
                if escaped:
                    escaped = False
                elif char == '\\':
                    escaped = True
                elif char == '\'':
                    in_char = False
            else:
                if i + 1 < len(line) and char == '/' and line[i+1] == '/':
                    in_line_comment = True
                    i += 1
                elif i + 1 < len(line) and char == '/' and line[i+1] == '*':
                    in_block_comment = True
                    i += 1
                elif char == '"':
                    in_string = True
                elif char == '\'':
                    in_char = True
                else:
                    cleaned += char
            i += 1
            
        for char in cleaned:
            if char == '{':
                stack.append(line_num)
            elif char == '}':
                if stack:
                    stack.pop()
                else:
                    print(f"Extra closing brace '}}' at line {line_num}")

    print("\n--- Unclosed opening braces ---")
    for open_line in stack:
        print(f"Unclosed '{{' started at line {open_line}: {lines[open_line-1].strip()}")

find_braces_mismatch("/app/src/main/java/com/example/MainActivity.kt")
