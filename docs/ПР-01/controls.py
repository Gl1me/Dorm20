from pathlib import Path
import json,sqlite3
p=Path(__file__).parent
qs=json.loads((p/'queries.json').read_text('utf8'))
for i,q in enumerate(qs,1):
 c=sqlite3.connect(':memory:')
 c.executescript((p/'schema_apk.sql').read_text('utf8'))
 c.execute('PRAGMA foreign_keys=ON')
 n=str(31000+i)
 if i==1:c.execute('INSERT INTO Room(number,capacity) VALUES (?,2)',(n,))
 else:c.execute('INSERT INTO Student(card_no,full_name,group_name) VALUES (?,?,?)',(n,'Орлов '+n,'24ит17'))
 if i==4:c.execute("UPDATE Student SET group_name='25ИТ' WHERE card_no=?",(n,))
 if i==5:c.execute("DELETE FROM Student WHERE card_no=?",(n,))
 c.commit()
 v=c.execute(q,{'n':n}).fetchone()[0]
 assert v==int(i!=5)
 print('IT-0%d N=%s COUNT=%d SQLite OK'%(i,n,v))
 c.close()
c=sqlite3.connect(':memory:')
c.executescript((p/'schema_apk.sql').read_text('utf8'))
c.execute('pragma foreign_keys=on')
run=c.execute
def rejected(stmt):
 try:run(stmt)
 except sqlite3.IntegrityError:return
 raise AssertionError(stmt)
rejected("insert into Payment values(1,99,20790,12550)")
print('DBT-01 FK OK')
run("insert into Student values(1,'1','A','24')")
run('insert into Stay values(1,1,1,20788,NULL,10000)')
run('insert into Payment values(1,1,20790,12550)')
assert run('select amount,typeof(amount) from Payment').fetchone()==(12550,'integer')
print('DBT-02 12550 integer OK')
rejected("insert into Room values(3,'201',3)")
rejected("insert into Student values(2,'1','B','24')")
print('DBT-03 UNIQUE OK')
assert [r[2] for r in run('pragma index_info(index_Payment_stay_id_paid_day)')]==['stay_id','paid_day']
print('DBT-04 stay_id,paid_day OK')
