import sqlite3
db = sqlite3.connect('timetabler.db')
for x in db.execute("SELECT sql FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'"):
    print(x[0])
