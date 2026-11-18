## test-err-04.sl
   EXPLICIT FAIL
   Tests: fail inside try is caught by rescue
##

writeln "=== ERROR TEST 04: explicit fail ===";
try
   writeln "before fail";
   fail;
   writeln "should NOT reach here"
rescue
   writeln "caught: fail as expected"
end;
writeln "continuing after caught fail: OK";
