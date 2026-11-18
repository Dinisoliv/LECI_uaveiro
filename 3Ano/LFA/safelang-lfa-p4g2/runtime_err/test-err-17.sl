
##
   test-runtime-07.sl
   REAL CONVERSION RETRY LOOP
##

writeln "=== RUNTIME TEST 07 ===";

try
   r := real(read "Enter real: ");
rescue
   writeln "invalid real";
   retry
end;

writeln "accepted: ", string(r);

