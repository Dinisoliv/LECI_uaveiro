
##
   LIST INDEX OUT OF BOUNDS
##

writeln "=== RUNTIME TEST 11 ===";

nums := new list[integer]: list[integer];

1 >> nums;
2 >> nums;

try
   writeln string(nums[99])
rescue
   writeln "caught invalid list access: OK"
end;

