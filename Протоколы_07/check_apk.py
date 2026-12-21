"""Run from the extracted package with Python 3. Uses only an in-memory SQLite database."""
from pathlib import Path
import struct,hashlib,zipfile,sqlite3
root=Path(__file__).resolve().parents[1]
apk=root/'Dorm20-1.0.apk'
print('APK SHA-256',hashlib.sha256(apk.read_bytes()).hexdigest())
sql=[]
with zipfile.ZipFile(apk) as z:
 assert z.testzip() is None
 for name in z.namelist():
  if not name.endswith('.dex'):continue
  b=z.read(name)
  assert hashlib.sha1(b[32:]).digest()==b[12:32]
  print(name,'OK')
  size,off=struct.unpack_from('<II',b,56)
  for i in range(size):
   p=struct.unpack_from('<I',b,off+4*i)[0]
   while b[p]&128:p+=1
   s=b[p+1:b.index(b'\0',p+1)].decode('utf8','replace')
   if s.startswith(('CREATE TABLE','CREATE INDEX','CREATE UNIQUE','CREATE TRIGGER','INSERT INTO Room')):sql.append(s)
con=sqlite3.connect(':memory:')
run=con.execute
run('PRAGMA foreign_keys=ON')
for prefix in ['CREATE TABLE','CREATE UNIQUE','CREATE INDEX','CREATE TRIGGER','INSERT INTO Room']:
 for stmt in sql:
  if stmt.startswith(prefix):run(stmt)
def verify(label,ok):
 assert ok,label
 print('PASS',label)
def reject(label,q):
 try:run(q)
 except sqlite3.IntegrityError:verify(label,True)
 else:raise AssertionError(label)
verify('initial rooms',run('select number,capacity from Room order by id').fetchall()==[('201',2),('202',2)])
reject('duplicate room',"insert into Room values(3,'201',3)")
for i in range(1,4):run('insert into Student(id,card_no,full_name,group_name) values(?,?,?,?)',(i,str(i),'Test '+str(i),'24'))
reject('duplicate student card',"insert into Student values(4,'1','Other','24')")
run('insert into Stay(id,student_id,room_id,in_day,out_day,rate) values(1,1,1,20788,NULL,10000)')
reject('two active stays','insert into Stay values(2,1,2,20788,NULL,10000)')
run('insert into Stay values(2,2,1,20788,NULL,10000)')
reject('overcapacity','insert into Stay values(3,3,1,20788,NULL,10000)')
reject('reduce capacity below occupancy','update Room set capacity=1 where id=1')
reject('preserve history','delete from Student where id=1')
reject('unknown stay','insert into Payment values(1,99,20790,20000)')
run('insert into Payment values(1,1,20790,20000)')
run('update Stay set out_day=20791 where id=1')
run('insert into Stay values(3,3,1,20791,20791,10000)')
q=(root/'debtors.sql').read_text('utf-8-sig')
def debt(day):return {i:v for i,_,v in run(q,{'day':day})}
verify('checkout day excluded',debt(20791)[1]==10000)
verify('same day zero',3 not in debt(20791))
run('insert into Payment values(2,1,20792,10000)')
verify('payment after checkout and historical report',1 not in debt(20792) and debt(20791)[1]==10000)
verify('integrity',not run('pragma foreign_key_check').fetchall() and run('pragma integrity_check').fetchone()==('ok',))
