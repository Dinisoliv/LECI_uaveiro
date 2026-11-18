## test-err-01.sl
   INVALID INTEGER INPUT then valid input
   Tests: try/rescue/retry on bad integer read
##

writeln "=== ERROR TEST 01: invalid integer input ===";
try
   n := integer(read "Enter integer: ");
rescue
   writeln "caught: not a valid integer";
   retry
end;
writeln "got: ", string(n);
