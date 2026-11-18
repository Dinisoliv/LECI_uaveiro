
##
   test-runtime-05.sl
   NESTED RETRIES
##

writeln "=== RUNTIME TEST 05 ===";

attempts := 0: integer;

try

   try

      attempts := attempts + 1;

      if attempts < 3 then
         fail
      end;

      writeln "inner success";

   rescue

      writeln "inner retry";

      retry

   end

rescue

   writeln "outer rescue"

end;

