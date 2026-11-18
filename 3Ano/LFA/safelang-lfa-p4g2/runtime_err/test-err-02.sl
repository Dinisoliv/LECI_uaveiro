## test-err-02.sl
   INVALID REAL INPUT then valid input
   Tests: try/rescue/retry on bad real read
##

writeln "=== ERROR TEST 02: invalid real input ===";
try
   r := real(read "Enter real: ");
rescue
   writeln "caught: not a valid real";
   retry
end;
writeln "got: ", string(r);
