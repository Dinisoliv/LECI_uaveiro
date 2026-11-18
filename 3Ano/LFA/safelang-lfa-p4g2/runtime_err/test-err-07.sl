## test-err-07.sl
   NESTED TRY: inner fail caught by inner rescue
   Tests: errors do not leak to outer rescue
##

writeln "=== ERROR TEST 07: nested try ===";
try
   writeln "outer try start";
   try
      writeln "inner try start";
      fail;
      writeln "should NOT reach here"
   rescue
      writeln "inner rescue caught: OK"
   end;
   writeln "outer try continues after inner: OK"
rescue
   writeln "outer rescue (should NOT appear)"
end;
writeln "after all: OK";
