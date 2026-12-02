import re
from pathlib import Path
src = Path(r'D:\AI_STU_00\Master_Test_todo\YL_APP_Source\YL_APP\entry\src\main\ets\constants\LevelQuotes.ets').read_text(encoding='utf-8')
quotes = re.findall(r"^\s*'([^']*)',?\s*$", src, re.M)
assert len(quotes) == 100, len(quotes)
out = Path(r'D:\AI_STU_00\Master_Test_todo\YL_APP_Android\app\src\main\java\com\yl\focus\core\LevelQuotes.kt')
out.write_text('package com.yl.focus.core\n\nobject LevelQuotes {\n    val all: List<String> = listOf(\n' + ''.join(f'        "{q}",\n' for q in quotes) + '    )\n\n    fun forLevel(level: Int, quoteLevel: Int = 100): String {\n        if (level <= quoteLevel && level <= all.size) return all[level - 1]\n        return "目标已经完成，第 ${level - quoteLevel + 1} 次超越。你还在往前走。"\n    }\n}\n', encoding='utf-8')
print(f'Generated {len(quotes)} quotes')
