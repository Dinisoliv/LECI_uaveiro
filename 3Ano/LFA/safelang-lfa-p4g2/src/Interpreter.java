import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import measurements.Dimension;
import measurements.Value;

@SuppressWarnings("CheckReturnValue")
public class Interpreter extends SafeLangBaseVisitor<Value> {

   private Map<String, Value> variables = new HashMap<>();

   private Map<String, String> dimensions =
      new HashMap<>();

   private Map<String, String> dimensionUnits =
      new HashMap<>();

   private Map<String, Dimension> dimensionDefs =
      new HashMap<>();

   private boolean retryFlag = false;

   private Scanner sc;

    private static class RetrySignal extends RuntimeException {
      RetrySignal() { super(null, null, true, false); }
   }

@Override public Value visitProgram(
   SafeLangParser.ProgramContext ctx
) {

   if (sc == null) {

      sc = new Scanner(System.in);
   }

   return visitChildren(ctx);
}

    

   @Override public Value visitStatement(
      SafeLangParser.StatementContext ctx
   ) {

      return visitChildren(ctx);
   }

   @Override public Value visitUseStmt(
      SafeLangParser.UseStmtContext ctx
   ) {

      String fileName =
         ctx.STRING_LIT().getText();

      fileName = fileName.substring(
         1,
         fileName.length() - 1
      );

      try {

         CharStream input =
            CharStreams.fromFileName(
               "../examples/" + fileName
            );

         SafeLangLexer lexer =
            new SafeLangLexer(input);

         CommonTokenStream tokens =
            new CommonTokenStream(lexer);

         SafeLangParser parser =
            new SafeLangParser(tokens);

         visit(parser.program());
      }
      catch (Exception e) {

         throw new RuntimeException(
            "Could not load file: " +
            fileName
         );
      }

      return null;
   }

   @Override public Value visitPrefixDef(
      SafeLangParser.PrefixDefContext ctx
   ) {

      return null;
   }

   @Override public Value visitBaseTypeDef(
   SafeLangParser.BaseTypeDefContext ctx
) {

   String typeName =
      ctx.ID(0).getText();

   String baseType =
      ctx.numericBase().getText();

   dimensions.put(typeName, baseType);

   dimensionDefs.put(
      typeName,
      Dimension.base(typeName)
   );

   if (ctx.ID().size() > 1) {

      int suffixIdx =
         ctx.ID().size() > 2 ? 2 : 1;

      String displayUnit =
         ctx.ID(suffixIdx).getText();

      dimensionUnits.put(
         typeName,
         displayUnit
      );

      String unitName =
         ctx.ID(1).getText();

      Value unit;

      if (baseType.startsWith("integer")) {

         unit = new Value(typeName, 1);
      }
      else {

         unit = new Value(typeName, 1.0);
      }

      variables.put(unitName, unit);
   }

   return null;
}

   @Override public Value visitDerivedTypeDef(
      SafeLangParser.DerivedTypeDefContext ctx
   ) {

      String typeName =
         ctx.ID().getText();

      Dimension dim =
         evalDimension(ctx.dimExpr());

      dimensionDefs.put(typeName, dim);

      dimensions.put(
         typeName,
         ctx.numericBase().getText()
      );

      String unitString =
         buildUnitString(dim);

      dimensionUnits.put(
         typeName,
         unitString
      );

      return null;
   }

   @Override public Value visitNumericBase(
      SafeLangParser.NumericBaseContext ctx
   ) {

      return null;
   }

   @Override public Value visitDimExpr(
      SafeLangParser.DimExprContext ctx
   ) {

      return null;
   }

   @Override public Value visitUnitDefStmt(
      SafeLangParser.UnitDefStmtContext ctx
   ) {

      String dimType =
         ctx.ID(0).getText();

      String unitName =
         ctx.ID(1).getText();

      Value value = visit(ctx.expr());

      variables.put(
         unitName,
         new Value(dimType, value.getVal())
      );

      return null;
   }

   @Override public Value visitDeclOnly(
      SafeLangParser.DeclOnlyContext ctx
   ) {

      String id = ctx.ID().getText();

      String type =
         ctx.typeRef().getText();

      Value value;

      switch (type) {

         case "integer":

            value = new Value(
               "integer",
               0
            );

            break;

         case "real":

            value = new Value(
               "real",
               0.0
            );

            break;

         case "boolean":

            value = new Value(
               "boolean",
               0
            );

            break;

         case "string":

            value = new Value(
               "string",
               ""
            );

            break;

         default:

            value = new Value(
               type,
               0.0
            );

            break;
      }

      variables.put(id, value);

      return value;
   }

   @Override public Value visitDeclAssign(
      SafeLangParser.DeclAssignContext ctx
   ) {

      String id = ctx.ID().getText();

      String declaredType =
         ctx.typeRef().getText();

      Value value = visit(ctx.expr());


      if (
   declaredType.startsWith("list")
   &&
   value.isList()
) {

   variables.put(id, value);

   return value;
}

      if (
      !value.assignableTo(declaredType)
      &&
      !(
         dimensions.containsKey(declaredType)
         &&
         dimensions.get(declaredType)
            .startsWith(value.getType())
      )
   ) {

   throw new RuntimeException(
      "Incompatible assignment."
   );
}

      variables.put(id, value);

      return value;
   }

   @Override public Value visitDeclAssignTry(
      SafeLangParser.DeclAssignTryContext ctx
   ) {

      String id = ctx.ID().getText();

      Value value;

      try {

         value = visit(ctx.expr());
      }
      catch (Exception e) {

         throw new RuntimeException(
            "[line " +
            ctx.getStart().getLine() +
            "] ERROR: " +
            e.getMessage()
         );
      }

      if (ctx.typeRef() != null) {

         String targetType =
            ctx.typeRef().getText();

         switch (targetType) {

            case "integer":

               if (value.isString()) {

                  value = new Value(
                     "integer",
                     Integer.parseInt(
                        value.getStrVal()
                     )
                  );
               }
               else {

                  value = new Value(
                     "integer",
                     (int)value.getVal()
                  );
               }

               break;

            case "real":

               if (value.isString()) {

                  value = new Value(
                     "real",
                     parseReal(
                        value.getStrVal()
                     )
                  );
               }
               else {

                  value = new Value(
                     "real",
                     value.getVal()
                  );
               }

               break;

            case "string":

               value = new Value(
                  "string",
                  valueToString(value)
               );

               break;

            case "boolean":

               value = new Value(
                  "boolean",
                  value.asBoolean()
                     ? 1
                     : 0
               );

               break;
         }
      }

      variables.put(id, value);

      return value;
   }

 @Override public Value visitAssignStmt(
   SafeLangParser.AssignStmtContext ctx
) {

   String id = ctx.ID().getText();

   Value value;

   try {

      value = visit(ctx.expr());
   }
   catch (Exception e) {

      throw new RuntimeException(
         "[line " +
         ctx.getStart().getLine() +
         "] ERROR: " +
         e.getMessage()
      );
   }

   if (!variables.containsKey(id)) {

      variables.put(id, value);

      return value;
   }

   Value oldValue =
      variables.get(id);

   if (
      !value.assignableTo(
         oldValue.getType()
      )
      &&
      !(
         dimensions.containsKey(
            oldValue.getType()
         )
         &&
         dimensions.get(
            oldValue.getType()
         ).startsWith(
            value.getType()
         )
      )
   ) {

      throw new RuntimeException(
         "Incompatible assignment."
      );
   }

   variables.put(id, value);

   return value;
}

   @Override public Value visitAppendStmt(
   SafeLangParser.AppendStmtContext ctx
) {

   Value value =
      visit(ctx.expr());

   String listName =
      ctx.ID().getText();

   Value list =
      variables.get(listName);

   list.getListVal().add(value);

   return null;
}

   @Override public Value visitTypeRef(
      SafeLangParser.TypeRefContext ctx
   ) {

      return null;
   }

   @Override public Value visitWriteStmt(
      SafeLangParser.WriteStmtContext ctx
   ) {

      if (ctx.exprList() != null) {

         for (
            SafeLangParser.ExprContext expr :
            ctx.exprList().expr()
         ) {

            Value value =
               visit(expr);

            System.out.print(
               valueToString(value)
            );
         }
      }

      if (ctx.WRITELN() != null) {

         System.out.println();
      }

      return null;
   }

   @Override public Value visitAssertStmt(
      SafeLangParser.AssertStmtContext ctx
   ) {

      Value cond =
         visit(ctx.expr());

      if (!cond.asBoolean()) {

         throw new RuntimeException(
            "Assertion failed."
         );
      }

      return null;
   }

   @Override public Value visitFailStmt(
      SafeLangParser.FailStmtContext ctx
   ) {

      throw new RuntimeException(
         "fail"
      );
   }
@Override public Value visitTryStmt(
      SafeLangParser.TryStmtContext ctx
   ) {
      while (true) {
         try {
            visit(ctx.block(0));
            return null;
         }
         catch (RetrySignal r) {
            // retry from inside the try block itself — loop again
         }
         catch (Exception e) {
            if (ctx.block().size() > 1) {
               try {
                  visit(ctx.block(1));
               }
               catch (RetrySignal r) {
                  continue; // retry from rescue block — loop again
               }
            }else{
               throw e;
            }
            return null;
         }
      }
   }

@Override public Value visitRetryStmt(
      SafeLangParser.RetryStmtContext ctx
   ) {
      throw new RetrySignal();
   }

   @Override public Value visitIfStmt(
      SafeLangParser.IfStmtContext ctx
   ) {

      Value cond =
         visit(ctx.expr());

      if (cond.asBoolean()) {

         visit(ctx.block(0));
      }
      else if (
         ctx.block().size() > 1
      ) {

         visit(ctx.block(1));
      }

      return null;
   }

   @Override public Value visitForStmt(
      SafeLangParser.ForStmtContext ctx
   ) {

      String id =
         ctx.ID().getText();

      int start =
         (int)visit(
            ctx.expr(0)
         ).getVal();

      int end =
         (int)visit(
            ctx.expr(1)
         ).getVal();

      for (
         int i = start;
         i <= end;
         i++
      ) {

         variables.put(
            id,
            new Value(
               "integer",
               i
            )
         );

         visit(ctx.block());
      }

      return null;
   }

 @Override public Value visitWhileStmt(
      SafeLangParser.WhileStmtContext ctx
   ) {
      while (visit(ctx.expr()).asBoolean()) {
         visit(ctx.block());
      }
      return null;
   }

@Override public Value visitUntilStmt(
   SafeLangParser.UntilStmtContext ctx
) {

   do {

      visit(ctx.block());

   } while (
      !visit(ctx.expr())
         .asBoolean()
   );

   return null;
}

@Override public Value visitExprRead(
      SafeLangParser.ExprReadContext ctx
   ) {
      String prompt = ctx.STRING_LIT().getText();
      prompt = prompt.substring(1, prompt.length() - 1);

      System.out.print(prompt);
      System.out.flush();

      String input = "";
      while (input.isEmpty()) {
         input = sc.nextLine().trim();
      }

      return new Value("string", input);
   }
   @Override public Value visitBlock(
      SafeLangParser.BlockContext ctx
   ) {

      return visitChildren(ctx);
   }

   @Override public Value visitExprStmt(
      SafeLangParser.ExprStmtContext ctx
   ) {

      return visit(ctx.expr());
   }

   @Override public Value visitExprInt(
      SafeLangParser.ExprIntContext ctx
   ) {

      int value =
         Integer.parseInt(
            ctx.getText()
         );

      return new Value(
         "integer",
         value
      );
   }

   @Override public Value visitExprNot(
      SafeLangParser.ExprNotContext ctx
   ) {

      return visit(ctx.expr()).not();
   }

@Override public Value visitExprTypeConv(
   SafeLangParser.ExprTypeConvContext ctx
) {

   String targetType =
      ctx.ID().getText();

   Value value =
      visit(ctx.expr());

   switch (targetType) {

      case "integer":

         return new Value(
            "integer",
            (int)value.getVal()
         );

      case "real":

         return new Value(
            "real",
            value.getVal()
         );

      case "boolean":

         return new Value(
            "boolean",
            value.asBoolean()
               ? 1
               : 0
         );

      case "string":

         return new Value(
            "string",
            value.toString()
         );
   }

   return new Value(
      targetType,
      value.getVal()
   );
}

   @Override public Value visitExprAddSub(
      SafeLangParser.ExprAddSubContext ctx
   ) {

      Value left =
         visit(ctx.expr(0));

      Value right =
         visit(ctx.expr(1));

      if (!left.compatible(right)) {

         throw new RuntimeException(
            "Incompatible dimensions."
         );
      }

      if (ctx.ADD() != null) {

         if (
            left.isString() ||
            right.isString()
         ) {

            return new Value(
               "string",
               valueToString(left) +
               valueToString(right)
            );
         }

         return left.add(right);
      }

      return left.sub(right);
   }

@Override public Value visitExprNewList(
   SafeLangParser.ExprNewListContext ctx
) {

   String text = ctx.getText();

   String type =
      text.substring(3);

   return new Value(
      type,
      new java.util.ArrayList<>()
   );
}

   @Override public Value visitExprUnary(
      SafeLangParser.ExprUnaryContext ctx
   ) {

      Value value =
         visit(ctx.expr());

      if (ctx.ADD() != null) {
         return value;
      }

      return value.negate();
   }

   @Override public Value visitExprFormat(
      SafeLangParser.ExprFormatContext ctx
   ) {

      String str =
         valueToString(
            visit(ctx.expr(0))
         );

      int width =
         (int)visit(
            ctx.expr(1)
         ).getVal();

      return new Value(
         "string",
         String.format(
            "%" + width + "s",
            str
         )
      );
   }

   @Override public Value visitExprParen(
      SafeLangParser.ExprParenContext ctx
   ) {

      return visit(ctx.expr());
   }

   @Override public Value visitExprLength(
      SafeLangParser.ExprLengthContext ctx
   ) {

      Value list = visit(ctx.expr());

      return new Value(
         "integer",
         list.getListVal().size()
      );
   }

   @Override public Value visitExprOr(
      SafeLangParser.ExprOrContext ctx
   ) {

      Value left =
         visit(ctx.expr(0));

      Value right =
         visit(ctx.expr(1));

      return left.or(right);
   }

@Override public Value visitExprListAccess(
   SafeLangParser.ExprListAccessContext ctx
) {

   String listName =
      ctx.ID().getText();

   Value list =
      variables.get(listName);

   Value idx =
      visit(ctx.expr());

   int index =
      (int)idx.getVal();

   return list
      .getListVal()
      .get(index - 1);
}

   @Override public Value visitExprString(
      SafeLangParser.ExprStringContext ctx
   ) {

      String text =
         ctx.getText();

      text =
         text.substring(
            1,
            text.length() - 1
         );

      return new Value(
         "string",
         text
      );
   }

   @Override public Value visitExprBool(
      SafeLangParser.ExprBoolContext ctx
   ) {

      boolean b =
         ctx.getText()
         .equals("true");

      return new Value(
         "boolean",
         b ? 1 : 0
      );
   }

   @Override public Value visitExprAnd(
      SafeLangParser.ExprAndContext ctx
   ) {

      Value left =
         visit(ctx.expr(0));

      Value right =
         visit(ctx.expr(1));

      return left.and(right);
   }

   @Override public Value visitExprBuiltinConv(
      SafeLangParser.ExprBuiltinConvContext ctx
   ) {

      String targetType =
         ctx.getChild(0).getText();

      Value value =
         visit(ctx.expr());

      switch (targetType) {

         case "integer":

            if (value.isString()) {

               return new Value(
                  "integer",
                  parseInteger(
                     value.getStrVal()
                  )
               );
            }

            return new Value(
               "integer",
               (int)value.getVal()
            );

         case "real":

            if (value.isString()) {

               return new Value(
                  "real",
                  parseReal(
                     value.getStrVal()
                  )
               );
            }

            return new Value(
               "real",
               value.getVal()
            );

         case "string":

            return new Value(
               "string",
               valueToString(value)
            );

         case "boolean":

            return new Value(
               "boolean",
               value.asBoolean()
                  ? 1
                  : 0
            );
      }

         if (dimensions.containsKey(targetType)) {

         return new Value(
            targetType,
            value.getVal()
         );
      }

      return value;
   }

   @Override public Value visitExprId(
      SafeLangParser.ExprIdContext ctx
   ) {

      String id =
         ctx.ID().getText();

      if (!variables.containsKey(id)) {

         throw new RuntimeException(
            "Variable '" +
            id +
            "' not declared."
         );
      }

      return variables.get(id);
   }

   @Override public Value visitExprPow(
      SafeLangParser.ExprPowContext ctx
   ) {

      Value left =
         visit(ctx.expr(0));

      Value right =
         visit(ctx.expr(1));

      return left.pow(right);
   }

   @Override public Value visitExprReal(
      SafeLangParser.ExprRealContext ctx
   ) {

      double value =
         parseReal(
            ctx.getText()
         );

      return new Value(
         "real",
         value
      );
   }

@Override public Value visitExprMulDiv(
   SafeLangParser.ExprMulDivContext ctx
) {

   Value left =
      visit(ctx.expr(0));

   Value right =
      visit(ctx.expr(1));

   if (right.isBoolean()) {

      right = new Value(
         "integer",
         right.asBoolean() ? 1 : 0
      );
   }

   if (left.isBoolean()) {

      left = new Value(
         "integer",
         left.asBoolean() ? 1 : 0
      );
   }

   String lt =
      left.getType();

   String rt =
      right.getType();

   boolean leftScalar =
      lt.equals("integer") ||
      lt.equals("real");

   boolean rightScalar =
      rt.equals("integer") ||
      rt.equals("real");

   if (ctx.MUL() != null) {

      if (
         leftScalar &&
         rightScalar
      ) {

         return left.mul(right);
      }

      if (
         leftScalar &&
         !rightScalar
      ) {

         return new Value(
            rt,
            left.getVal() *
            right.getVal()
         );
      }

      if (
         !leftScalar &&
         rightScalar
      ) {

         return new Value(
            lt,
            left.getVal() *
            right.getVal()
         );
      }

      String resultType =
         findDerivedType(
            dimensionDefs
            .get(lt)
            .multiply(
               dimensionDefs
               .get(rt)
            )
         );

      if (resultType == null) {

         throw new RuntimeException(
            "Unknown derived dimension."
         );
      }

      return new Value(
         resultType,
         left.getVal() *
         right.getVal()
      );
   }

   if (ctx.DIV() != null) {

      if (
         !leftScalar &&
         !rightScalar
      ) {

         String resultType =
            findDerivedType(
               dimensionDefs
               .get(lt)
               .divide(
                  dimensionDefs
                  .get(rt)
               )
            );

            if (resultType == null) {

               throw new RuntimeException(
                  "Unknown derived dimension."
               );
            }

            return new Value(
               resultType,
               left.getVal() /
               right.getVal()
            );
      }

      if (
         !leftScalar &&
         rightScalar
      ) {

         return new Value(
            lt,
            left.getVal() /
            right.getVal()
         );
      }

      return left.div(right);
   }

   if (ctx.IDIV() != null) {

      return left.quo(right);
   }
   return left.rem(right);
}
@Override public Value visitExprRel(
   SafeLangParser.ExprRelContext ctx
) {

   Value left =
      visit(ctx.expr(0));

   Value right =
      visit(ctx.expr(1));

   if (!left.compatible(right)) {

      throw new RuntimeException(
         "Incompatible dimensions."
      );
   }

   if (ctx.EQ() != null) {
      return left.eq(right);
   }

   if (ctx.NEQ() != null) {
      return left.neq(right);
   }

   if (ctx.LT() != null) {
      return left.lt(right);
   }

   if (ctx.GT() != null) {
      return left.gt(right);
   }

   if (ctx.LE() != null) {
      return left.le(right);
   }

   return left.ge(right);
}

   @Override public Value visitIntLit(
      SafeLangParser.IntLitContext ctx
   ) {

      return null;
   }

   @Override public Value visitRealLit(
      SafeLangParser.RealLitContext ctx
   ) {

      return null;
   }

   @Override public Value visitExprList(
      SafeLangParser.ExprListContext ctx
   ) {

      return null;
   }

   private String valueToString(
      Value val
   ) {

      if (val == null) {
         return "null";
      }

      String type =
         val.getType();

      switch (type) {

         case "string":
         case "integer":
         case "boolean":
         case "real":

            return val.toString();

         default:

            String unit =
               dimensionUnits.get(type);

            return unit != null
               ? val.toString() + unit
               : val.toString();
      }
   }

   private Dimension evalDimension(
      SafeLangParser.DimExprContext ctx
   ) {

      if (ctx.ID() != null) {

         return dimensionDefs.get(
            ctx.ID().getText()
         );
      }

      if (ctx.POW() != null) {

         Dimension base =
            evalDimension(
               ctx.dimExpr(0)
            );

         int exp =
            Integer.parseInt(
               ctx.intLit().getText()
            );

         return base.pow(exp);
      }

      Dimension left =
         evalDimension(
            ctx.dimExpr(0)
         );

      Dimension right =
         evalDimension(
            ctx.dimExpr(1)
         );

      if (ctx.MUL() != null) {
         return left.multiply(right);
      }

      return left.divide(right);
   }

   private String findDerivedType(
      Dimension dim
   ) {

      for (
         Map.Entry<String, Dimension> entry :
         dimensionDefs.entrySet()
      ) {

         if (
            entry.getValue().equals(dim)
         ) {

            return entry.getKey();
         }
      }

      return null;
   }

  private double parseReal(
   String s
) {

   try {

      return Double.parseDouble(s);
   }
   catch (Exception e) {

      throw new RuntimeException(
         "unable to convert string to real"
      );
   }
}

private int parseInteger(
   String s
) {

   try {

      return Integer.parseInt(s);
   }
   catch (Exception e) {

      throw new RuntimeException(
         "unable to convert string to integer"
      );
   }
}

   private String buildUnitString(
      Dimension dim
   ) {

      StringBuilder num =
         new StringBuilder();

      StringBuilder den =
         new StringBuilder();

      for (
         Map.Entry<String, Integer> e :
         dim.getExponents().entrySet()
      ) {

         String unit =
            dimensionUnits.get(
               e.getKey()
            );

         if (unit == null) {
            unit = e.getKey();
         }

         int exp = e.getValue();

         if (exp > 0) {

            for (
               int i = 0;
               i < exp;
               i++
            ) {

               if (num.length() > 0) {
                  num.append("*");
               }

               num.append(unit);
            }
         }
         else {

            for (
               int i = 0;
               i < -exp;
               i++
            ) {

               if (den.length() > 0) {
                  den.append("*");
               }

               den.append(unit);
            }
         }
      }

      if (den.length() == 0) {
         return num.toString();
      }

      return num + "/" + den;
   }
}