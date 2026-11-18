## test-err-03.sl
   ASSERT FAILURE
   Tests: assert throws when condition is false
##

writeln "=== ERROR TEST 03: assert failure ===";
x := 3: integer;
try
   assert x > 10;
   writeln "should NOT reach here"
rescue
   writeln "caught: assertion failed as expected"
end;
writeln "continuing after caught assert: OK";
