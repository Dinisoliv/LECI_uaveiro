## test-err-10.sl
   DIVISION BY ZERO (integer)
   Tests: dividing by zero is caught by try/rescue
##

writeln "=== ERROR TEST 10: division by zero ===";
a := 10: integer;
b := 0: integer;
try
   r := a // b;
   writeln "result: ", string(r);
   writeln "should NOT reach here"
rescue
   writeln "caught: division by zero as expected"
end;
writeln "continuing after caught error: OK";
