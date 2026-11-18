
##
   test-runtime-06.sl
   INVALID APPEND TARGET
##

writeln "=== RUNTIME TEST 16 ===";

x := 10: integer;

try
   5 >> x;
rescue
   writeln "caught invalid append: OK"
end;

