
##
   test-runtime-02.sl
   DIVISION BY ZERO
##

writeln "=== RUNTIME TEST 12 ===";

try
   x := 10 // 0: integer;
   writeln "should not appear"
rescue
   writeln "caught division by zero: OK"
end;

