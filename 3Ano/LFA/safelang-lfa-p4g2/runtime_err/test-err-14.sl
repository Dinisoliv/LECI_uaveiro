
##
   test-runtime-04.sl
   INVALID INTEGER CONVERSION
##

writeln "=== RUNTIME TEST 14 ===";

try
   x := integer("abc"): integer;
rescue
   writeln "caught invalid integer conversion: OK"
end;

