## SECTION 1: Integer arithmetic ##

a := 10: integer;
b := 3: integer;
writeln "=== SECTION 1: Integer arithmetic ===";
writeln "a = ", string(a);
writeln "b = ", string(b);
writeln "a + b = ", string(a + b);
writeln "a - b = ", string(a - b);
writeln "a * b = ", string(a * b);
writeln "a // b = ", string(a // b);
writeln "a \\ b = ", string(a \\ b);

## SECTION 2: Real arithmetic ##

writeln "=== SECTION 2: Real arithmetic ===";
r: real;
r := 2/3;
writeln "2/3 = ", string(r);
r := 1.333;
writeln "1.333 = ", string(r);
r := 0.3e10;
writeln "0.3e10 = ", string(r);
r := 1.4e-10;
writeln "1.4e-10 = ", string(r);
writeln "2^10 = ", string(2^10);

## SECTION 3: Boolean and relational ##

writeln "=== SECTION 3: Boolean and relational ===";
writeln "10 = 10 => ", string(10 = 10);
writeln "10 <> 3 => ", string(10 <> 3);
writeln "5 < 10 => ", string(5 < 10);
writeln "5 > 10 => ", string(5 > 10);
writeln "5 <= 5 => ", string(5 <= 5);
writeln "6 >= 5 => ", string(6 >= 5);
writeln "not true => ", string(not true);
writeln "true and false => ", string(true and false);
writeln "true or false => ", string(true or false);

## SECTION 4: Operator precedence ##

writeln "=== SECTION 4: Operator precedence ===";
writeln "8 \\ 2 <> 0 => ", string(8 \\ 2 <> 0);
writeln "9 \\ 2 <> 0 => ", string(9 \\ 2 <> 0);
writeln "7 \\ 3 <> 0 => ", string(7 \\ 3 <> 0);
writeln "6 \\ 3 <> 0 => ", string(6 \\ 3 <> 0);
writeln "true or false and false => ", string(true or false and false);
writeln "2 + 3 > 4 => ", string(2 + 3 > 4);
writeln "2 * 3 = 6 => ", string(2 * 3 = 6);

## SECTION 5: Strings and format ##

writeln "=== SECTION 5: Strings ===";
s := "Hello": string;
writeln s, ", World!";
writeln format("NMEC:", 10), format("Name", 30), format("Grade:", 10);
writeln format("12345", 10), format("Alice", 30), format("18", 10);

## SECTION 6: Type conversions ##

writeln "=== SECTION 6: Type conversions ===";
writeln "integer(3.9) = ", string(integer(3.9));
writeln "real(7) = ", string(real(7));
writeln "string(123) = ", string(123);
writeln "boolean(1) = ", string(boolean(1));
writeln "boolean(0) = ", string(boolean(0));

## SECTION 7: if/else ##

writeln "=== SECTION 7: if/else ===";
x := 7: integer;
if x > 5 then
   writeln "x is greater than 5"
else
   writeln "x is 5 or less"
end;
if x \\ 2 = 0 then
   writeln "x is even"
else
   writeln "x is odd"
end;

## SECTION 8: for loop ##

writeln "=== SECTION 8: for loop ===";
sum := 0: integer;
i: integer;
for i := 1 to 5 do
   sum := sum + i
end;
writeln "sum 1..5 = ", string(sum);
write "squares: ";
for i := 1 to 6 do
   write string(i*i), " "
end;
writeln;

## SECTION 9: while and until ##

writeln "=== SECTION 9: while/until ===";
n := 1: integer;
while n <= 16 do
   n := n * 2
end;
writeln "first power of 2 > 16: ", string(n);
n := 100;
until n \\ 7 = 0 do
   n := n + 1
end;
writeln "first multiple of 7 >= 100: ", string(n);

## SECTION 10: try/rescue/retry ##

writeln "=== SECTION 10: try/rescue/retry ===";
try
   fail
rescue
   writeln "rescue caught the fail: OK"
end;
try
   try
      fail
   rescue
      writeln "inner rescue caught: OK"
   end
rescue
   writeln "outer rescue (should NOT appear)"
end;
assert 2 + 2 = 4;
writeln "assert 2+2=4 passed: OK";
writeln "--- prime finder ---";
try
   N := integer(read "Number of primes: ");
   if N <= 1 then
      fail
   end
rescue
   writeln "ERROR: invalid number";
   retry
end;
assert N >= 2;
pi := N: integer;
is_prime := pi = 2: boolean;
until is_prime do
   d := 3: integer;
   is_prime := pi \\ 2 <> 0;
   while d*d <= pi and is_prime do
      is_prime := pi \\ d <> 0;
      d := d + 2
   end;
   if not is_prime then
      pi := pi + 1
   end
end;
writeln "First prime >= ", string(N), " is ", string(pi);

## SECTION 11: Lists ##

writeln "=== SECTION 11: Lists ===";
nums := new list[integer]: list[integer];
1 >> nums;
2 >> nums;
3 >> nums;
5 >> nums;
8 >> nums;
writeln "length = ", string(length(nums));
writeln "nums[1] = ", string(nums[1]);
writeln "nums[3] = ", string(nums[3]);
writeln "nums[5] = ", string(nums[5]);
total := 0: integer;
for i := 1 to length(nums) do
   total := total + nums[i]
end;
writeln "sum of list = ", string(total);
words := new list[string]: list[string];
"alpha" >> words;
"beta" >> words;
"gamma" >> words;
writeln "words[2] = ", words[2];

## SECTION 12: Dimensional types ##

writeln "=== SECTION 12: Dimensional types ===";
type Length [meter,m]: real;
type Time [second,s]: real;
type Velocity := Length/Time: real;
l := 10*meter: Length;
t2 := 2*second: Time;
v := l/t2: Velocity;
writeln "l = ", string(l);
writeln "t = ", string(t2);
writeln "v = ", string(v);

## SECTION 13: safe assignment :=? ##

writeln "=== SECTION 13: Safe assignment ===";
ok :=? integer(42) :integer;
writeln "ok = ", string(ok);
try
   bad :=? integer("notanumber") :integer;
   writeln "should not reach here"
rescue
   writeln "safe assign failure caught: OK"
end;

## SECTION 14: Fibonacci ##

writeln "=== SECTION 14: Fibonacci ===";
fa := 0: integer;
fb := 1: integer;
write "fib: ", string(fa), " ", string(fb);
for k := 1 to 8 do
   fc := fa + fb: integer;
   fa := fb;
   fb := fc;
   write " ", string(fb)
end;
writeln;

## SECTION 15: Collatz ##

writeln "=== SECTION 15: Collatz(6) ===";
c := 6: integer;
write string(c);
until c = 1 do
   if c \\ 2 = 0 then
      c := c // 2
   else
      c := 3*c + 1
   end;
   write " ", string(c)
end;
writeln;

writeln "=== ALL SECTIONS COMPLETE ===";