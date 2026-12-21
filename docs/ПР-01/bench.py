from pathlib import Path
import sqlite3,time,tempfile,csv
p=Path(__file__).resolve().parent
schema=(p/'schema_apk.sql').read_text('utf8')
query=(p/'debtors.sql').read_text('utf8')
if __name__=='__main__':
 db=sqlite3.connect(':memory:')
 db.executescript(schema)
 db.execute('pragma foreign_keys=ON')
 run=db.execute
 for i in range(3,502):run('insert into Room values(?,?,2)',(i,str(i+200)))
 for i in range(1,1002):
  run('insert into Student values(?,?,?,?)',(i,str(i),'Test '+str(i),'24'))
  if i<=1000:
   run('insert into Stay values(?,?,?,20788,NULL,10000)',(i,i,(i+1)//2))
   run('insert into Payment values(?,?,20790,?)',(i,i,20000 if i%2 else 30000))
 db.commit()
 with (p/'SQLite.csv').open('w',newline='') as f:
  w=csv.writer(f);w.writerow(['run','report_ms','insert_ms','debtors','kopecks'])
  for i in range(-4,11):
   t=time.perf_counter_ns()
   rows=run(query,{'day':20790}).fetchall()
   read=(time.perf_counter_ns()-t)/1e6
   total=sum(s for _,_,s in rows)
   assert [r[0] for r in rows]==list(range(1,1001,2)) and total==5000000
   t=time.perf_counter_ns()
   run('begin immediate')
   assert run('select count(*) from Stay where student_id=1001 and out_day is null').fetchone()[0]==0
   assert run('select capacity-(select count(*) from Stay where room_id=501 and out_day is null) from Room where id=501').fetchone()[0]>0
   run('insert into Stay values(1001,1001,501,20790,NULL,10000)')
   db.commit()
   write=(time.perf_counter_ns()-t)/1e6
   assert run('select count(*) from Stay').fetchone()[0]==1001
   run('delete from Stay where id=1001');db.commit()
   if i>0:w.writerow([i,round(read,4),round(write,4),len(rows),total])
 db.close()

