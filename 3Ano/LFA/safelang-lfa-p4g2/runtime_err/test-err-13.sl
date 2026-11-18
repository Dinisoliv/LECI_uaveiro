
##
   test-runtime-03.sl
   RETRY AFTER INVALID LIST ACCESS
##

writeln "=== RUNTIME TEST 13 ===";

nums := new list[integer]: list[integer];

1 >> nums;
2 >> nums;
3 >> nums;

i := 99: integer;

try
   writeln string(nums[i])
rescue
   writeln "retrying with valid index";
   i := 2;
   retry
end;

