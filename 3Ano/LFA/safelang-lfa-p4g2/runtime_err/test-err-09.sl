## test-err-09.sl
   SAFE ASSIGN :=? catches conversion error inline
   Tests: :=? aborts program on failure (no rescue here)
   Expected: program prints error line and aborts
##

writeln "=== ERROR TEST 09: :=? aborts on bad conversion ===";
writeln "before bad assign";
x :=? integer("notanumber") :integer;
writeln "should NOT reach here";
