"""Проверки исходных скриптов SQLite в отдельной базе в памяти."""
from pathlib import Path
import sqlite3, sys, unittest
base = Path(sys.argv.pop(1)) if len(sys.argv)>1 else Path.cwd()
class Schema(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(':memory:')
        self.addCleanup(self.db.close)
        self.sql = self.db.execute
        self.db.executescript((base/'schema.sql').read_text('utf8'))
    def debts(self,day):
        return {i:amount for i,_,amount in self.sql((base/'debtors.sql').read_text('utf8'),{'day':20787+day})}
    def rejected(self,stmt):
        with self.assertRaises(sqlite3.IntegrityError):
            self.sql(stmt)
    def test_room_number(self):
        self.rejected("INSERT INTO Room VALUES(11,'201',3)")
    def test_capacity(self):
        self.sql('INSERT INTO Stay VALUES(11,1,2,20792,NULL,10000)')
        self.rejected('UPDATE Room SET capacity=1 WHERE id=2')
    def test_double_stay(self):
        self.rejected('INSERT INTO Stay VALUES(11,2,1,20792,NULL,10000)')
    def test_overflow(self):
        self.sql('UPDATE Room SET capacity=1 WHERE id=2')
        self.rejected('INSERT INTO Stay VALUES(11,1,2,20792,NULL,10000)')
    def test_history(self):
        self.rejected('DELETE FROM Student WHERE id=1')
        self.rejected('DELETE FROM Stay WHERE id=1')
    def test_same_day(self):
        self.sql('INSERT INTO Stay VALUES(11,1,1,20792,20792,10000)')
        self.assertEqual(self.debts(5)[1],10000)
    def test_closed(self):
        self.assertEqual(self.debts(4)[1],10000)
        self.assertEqual(self.debts(4)[2],20000)
    def test_future_payment(self):
        self.sql('INSERT INTO Payment VALUES(11,1,20792,10000)')
        self.assertNotIn(1,self.debts(5))
        self.assertEqual(self.debts(4)[1],10000)
    def test_foreign_key(self):
        self.rejected('INSERT INTO Payment VALUES(11,80,20792,10000)')
    def test_before_arrival(self):
        self.assertFalse(self.debts(0))
    def test_order(self):
        self.assertEqual(list(self.debts(4)),list(range(2,11))+[1])
if __name__=='__main__':
    unittest.main(verbosity=2)
