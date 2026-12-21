-- Параметр :day — выбранная дата в днях от 01.01.1970.
WITH per_stay AS (
 SELECT s.student_id,
   max(0,min(coalesce(s.out_day,:day+1),:day+1)-s.in_day)*s.rate
   - coalesce((SELECT sum(p.amount) FROM Payment p
     WHERE p.stay_id=s.id AND p.paid_day<=:day),0) AS balance
 FROM Stay s
)
SELECT st.id,st.full_name,sum(b.balance) AS debt
FROM per_stay b JOIN Student st ON st.id=b.student_id
GROUP BY st.id,st.full_name HAVING sum(b.balance)>0
ORDER BY debt DESC,st.id;
