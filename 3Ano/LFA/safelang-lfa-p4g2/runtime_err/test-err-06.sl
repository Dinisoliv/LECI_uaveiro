## test-err-06.sl
   MULTIPLE RETRIES until valid input
   Tests: rescue+retry loops until user gives valid value >= 1
##

writeln "=== ERROR TEST 06: multiple retries ===";
try
   v := integer(read "Enter positive integer: ");
   if v < 1 then
      fail
   end
rescue
   writeln "caught: must be positive, try again";
   retry
end;
writeln "accepted: ", string(v);
