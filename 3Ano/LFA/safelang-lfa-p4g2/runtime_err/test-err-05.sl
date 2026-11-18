## test-err-05.sl
   UNDECLARED VARIABLE
   Tests: accessing undeclared variable is caught
##

writeln "=== ERROR TEST 05: undeclared variable ===";
try
   writeln string(undeclaredVar)
rescue
   writeln "caught: undeclared variable as expected"
end;
writeln "continuing after caught error: OK";
