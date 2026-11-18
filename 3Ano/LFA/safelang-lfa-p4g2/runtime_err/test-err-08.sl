## test-err-08.sl
   NESTED TRY: inner fail NOT caught, bubbles to outer rescue
   Tests: fail without inner rescue propagates outward
##

writeln "=== ERROR TEST 08: fail bubbles to outer rescue ===";
try
   writeln "outer try start";
   try
      writeln "inner try start";
      fail
   end;
   writeln "should NOT reach here"
rescue
   writeln "outer rescue caught bubbled fail: OK"
end;
writeln "after all: OK";
