import ru.shkabarov.dorm.*;
import java.util.*;
class Bench {
 public static void main(String[] args) {
  var stays=new ArrayList<Stay>();
  var payments=new ArrayList<Payment>();
  for(int i=1;i<=1000;i++){
   stays.add(new Stay(i,i,(i+1)/2,20788,null,10000));
   payments.add(new Payment(i,i,20790,i%2==1?20000:30000));
  }
  var repo=new DebtRepository();
  System.out.println("run,ms,debtors,kopecks");
  for(int i=-4;i<=10;i++){
   long t=System.nanoTime();
   var rows=repo.debtorsOn(repo.balances(stays,payments,20790L));
   long elapsed=System.nanoTime()-t;
   long sum=rows.stream().mapToLong(Map.Entry::getValue).sum();
   if(sum!=5000000L || rows.size()!=500 || rows.get(0).getKey()!=1L || rows.get(499).getKey()!=999L)throw new AssertionError();
   if(i>0)System.out.printf(Locale.ROOT,"%d,%.4f,%d,%d%n",i,elapsed/1e6,rows.size(),sum);
  }
 }
}
