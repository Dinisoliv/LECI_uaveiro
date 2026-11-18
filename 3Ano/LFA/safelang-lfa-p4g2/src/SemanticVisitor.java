import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;

import measurements.Dimension;
import semantic.*;

@SuppressWarnings("CheckReturnValue")
public class SemanticVisitor extends SafeLangBaseVisitor<Type> {

    private final SymbolTable table = new SymbolTable();
    private final List<SemanticError> errors = new ArrayList<>();
    private final Map<String, String> dimensions = new HashMap<>();
    private final Map<String, Dimension> dimensionDefs = new HashMap<>();

    // maps type names like "Int8", "Real64" to their base numeric type
    private final Map<String, Type> numericTypeAliases = new HashMap<>();

    private boolean isCompatible(Type from, Type to) {
        if (from.subtype(to)) return true;
        return from.name().equals(to.name());
    }

    public List<SemanticError> getErrors() {
        return errors;
    }

    private void error(ParserRuleContext ctx, String message) {
        errors.add(new SemanticError(ctx.getStart().getLine(), message));
    }

    private Type getTypeFromText(String text) {
        switch (text) {
            case "integer": return new IntegerType();
            case "real":    return new RealType();
            case "string":  return new StringType();
            case "boolean": return new BooleanType();
        }

        if (text.startsWith("list[")) {
            String inner = text.substring(5, text.length() - 1);
            return new ListType(getTypeFromText(inner));
        }

        // numeric-width alias (Int8, Real64, …) → treat as base numeric type
        if (numericTypeAliases.containsKey(text)) {
            return numericTypeAliases.get(text);
        }

        return new DimensionalType(text, dimensionDefs.getOrDefault(text, Dimension.base(text)));
    }

    private boolean isNumeric(Type t) {
        return t instanceof IntegerType || t instanceof RealType;
    }

    private boolean isBoolean(Type t) {
        return t instanceof BooleanType;
    }

    private boolean isString(Type t) {
        return t instanceof StringType;
    }

    private boolean isDimensional(Type t) {
        return t instanceof DimensionalType;
    }


    @Override
    public Type visitProgram(SafeLangParser.ProgramContext ctx) {
        return visitChildren(ctx);
    }

    @Override
    public Type visitBlock(SafeLangParser.BlockContext ctx) {
        return visitChildren(ctx);
    }

    @Override
    public Type visitBaseTypeDef(SafeLangParser.BaseTypeDefContext ctx) {
        String typeName = ctx.ID(0).getText();
        String baseType = ctx.numericBase().getText();

        dimensions.put(typeName, baseType);
        dimensionDefs.put(typeName, Dimension.base(typeName));

        // create unit symbol automatically
        if (ctx.ID().size() > 1) {
            String unitName = ctx.ID(1).getText();
            table.put(new VariableSymbol(unitName, new DimensionalType(typeName, Dimension.base(typeName))));
        } else {
            if (baseType.startsWith("integer")) {
                numericTypeAliases.put(typeName, new IntegerType());
            } else if (baseType.startsWith("real")) {
                numericTypeAliases.put(typeName, new RealType());
            }
        }

        return null;
    }

    @Override
    public Type visitDerivedTypeDef(SafeLangParser.DerivedTypeDefContext ctx) {
        String typeName = ctx.ID().getText();
        Dimension dim = evalDimension(ctx.dimExpr());

        dimensionDefs.put(typeName, dim);
        dimensions.put(typeName, ctx.numericBase().getText());

        return null;
    }

    @Override
    public Type visitDeclOnly(SafeLangParser.DeclOnlyContext ctx) {
        String id = ctx.ID().getText();
        Type type = getTypeFromText(ctx.typeRef().getText());

        if (table.contains(id)) {
            error(ctx, "Variable already declared: " + id);
            return null;
        }

        table.put(new VariableSymbol(id, type));
        return null;
    }

    @Override
    public Type visitDeclAssign(SafeLangParser.DeclAssignContext ctx) {
        String id = ctx.ID().getText();
        Type declaredType = getTypeFromText(ctx.typeRef().getText());
        Type exprType = visit(ctx.expr());

        table.put(new VariableSymbol(id, declaredType));

        if (exprType != null && !isCompatible(exprType, declaredType)) {
            error(ctx, "Cannot assign " + exprType.name() + " to " + declaredType.name());
        }

        return null;
    }

    @Override
    public Type visitDeclAssignTry(SafeLangParser.DeclAssignTryContext ctx) {
        String id = ctx.ID().getText();
        Type declaredType = getTypeFromText(ctx.typeRef().getText());

        visit(ctx.expr());

        table.put(new VariableSymbol(id, declaredType));
        return null;
    }

    @Override
    public Type visitAssignStmt(SafeLangParser.AssignStmtContext ctx) {
        String id = ctx.ID().getText();
        Type exprType = visit(ctx.expr());

        if (!table.contains(id)) {
            if (exprType != null) {
                table.put(new VariableSymbol(id, exprType));
            }
            return null;
        }

        if (exprType == null) return null;

        Type variableType = table.get(id).type();

        if (!isCompatible(exprType, variableType)) {
            error(ctx, "Cannot assign " + exprType.name() + " to " + variableType.name());
        }

        return null;
    }

    @Override
    public Type visitExprNewList(SafeLangParser.ExprNewListContext ctx) {
        return new ListType(getTypeFromText(ctx.typeRef().getText()));
    }

    @Override
    public Type visitExprLength(SafeLangParser.ExprLengthContext ctx) {
        return new IntegerType();
    }

    @Override
    public Type visitExprListAccess(SafeLangParser.ExprListAccessContext ctx) {
        String id = ctx.ID().getText();

        if (!table.contains(id)) {
            error(ctx, "List not declared: " + id);
            return null;
        }

        Type t = table.get(id).type();

        if (!(t instanceof ListType l)) {
            error(ctx, "Variable is not a list.");
            return null;
        }

        return l.elementType();
    }

    @Override
    public Type visitAppendStmt(SafeLangParser.AppendStmtContext ctx) {
        String id = ctx.ID().getText();

        if (!table.contains(id)) {
            error(ctx, "List not declared: " + id);
            return null;
        }

        Type listType = table.get(id).type();

        if (!(listType instanceof ListType l)) {
            error(ctx, "Variable is not a list.");
            return null;
        }

        Type exprType = visit(ctx.expr());

        if (exprType != null && !isCompatible(exprType, l.elementType())) {
            error(ctx, "Invalid list element type.");
        }

        return null;
    }

    @Override
    public Type visitExprId(SafeLangParser.ExprIdContext ctx) {
        String id = ctx.ID().getText();

        if (!table.contains(id)) {
            error(ctx, "Variable not declared: " + id);
            return null;
        }

        return table.get(id).type();
    }

    @Override
    public Type visitExprInt(SafeLangParser.ExprIntContext ctx) {
        return new IntegerType();
    }

    @Override
    public Type visitExprReal(SafeLangParser.ExprRealContext ctx) {
        return new RealType();
    }

    @Override
    public Type visitExprString(SafeLangParser.ExprStringContext ctx) {
        return new StringType();
    }

    @Override
    public Type visitExprBool(SafeLangParser.ExprBoolContext ctx) {
        return new BooleanType();
    }

    @Override
    public Type visitExprRead(SafeLangParser.ExprReadContext ctx) {
        return new StringType();
    }

    @Override
    public Type visitExprBuiltinConv(SafeLangParser.ExprBuiltinConvContext ctx) {
        String target = ctx.getChild(0).getText();
        visit(ctx.expr());
        return getTypeFromText(target);
    }

    @Override
    public Type visitExprTypeConv(SafeLangParser.ExprTypeConvContext ctx) {
        String target = ctx.getChild(0).getText();  // was getChild(2)
        return getTypeFromText(target);
    }

    @Override
    public Type visitExprParen(SafeLangParser.ExprParenContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Type visitExprUnary(SafeLangParser.ExprUnaryContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Type visitExprPow(SafeLangParser.ExprPowContext ctx) {
        return visit(ctx.expr(0));
    }

    @Override
    public Type visitExprFormat(SafeLangParser.ExprFormatContext ctx) {
        return new StringType();
    }

    @Override
    public Type visitExprAddSub(SafeLangParser.ExprAddSubContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left == null || right == null) return null;

        // dimensional compatibility
        if (left instanceof DimensionalType l && right instanceof DimensionalType r) {
            if (!l.dimension().compatible(r.dimension())) {
                error(ctx, "Incompatible dimensions.");
                return null;
            }
            return left;
        }

        // string concatenation
        if (isString(left) || isString(right)) {
            return new StringType();
        }

        // numeric
        if (isNumeric(left) && isNumeric(right)) {
            if (left instanceof RealType || right instanceof RealType) {
                return new RealType();
            }
            return new IntegerType();
        }

        error(ctx, "Incompatible types.");
        return null;
    }

    @Override
    public Type visitExprMulDiv(SafeLangParser.ExprMulDivContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left == null || right == null) return null;

        // numeric × numeric
        if (isNumeric(left) && isNumeric(right)) {
            if (ctx.DIV() != null) return new RealType();
            if (left instanceof RealType || right instanceof RealType) return new RealType();
            return new IntegerType();
        }

        // scalar × dimensional
        if (isNumeric(left) && isDimensional(right)) return right;
        if (isDimensional(left) && isNumeric(right)) return left;

        // dimensional × dimensional
        if (left instanceof DimensionalType l && right instanceof DimensionalType r) {
            Dimension result = ctx.MUL() != null
                ? l.dimension().multiply(r.dimension())
                : l.dimension().divide(r.dimension());

            String derived = findDerivedType(result);

            if (derived == null) {
                error(ctx, "Unknown derived dimension.");
                return null;
            }

            return new DimensionalType(derived, result);
        }

        error(ctx, "Invalid arithmetic.");
        return null;
    }

    @Override
    public Type visitExprRel(SafeLangParser.ExprRelContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left == null || right == null) return null;

        if (!isCompatible(left, right) && !isCompatible(right, left)) {
            error(ctx, "Incompatible comparison.");
        }

        return new BooleanType();
    }

    @Override
    public Type visitExprAnd(SafeLangParser.ExprAndContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (!isBoolean(left) || !isBoolean(right)) {
            error(ctx, "Boolean expression expected.");
        }

        return new BooleanType();
    }

    @Override
    public Type visitExprOr(SafeLangParser.ExprOrContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (!isBoolean(left) || !isBoolean(right)) {
            error(ctx, "Boolean expression expected.");
        }

        return new BooleanType();
    }

    @Override
    public Type visitExprNot(SafeLangParser.ExprNotContext ctx) {
        Type expr = visit(ctx.expr());

        if (!isBoolean(expr)) {
            error(ctx, "Boolean expression expected.");
        }

        return new BooleanType();
    }

    @Override
    public Type visitIfStmt(SafeLangParser.IfStmtContext ctx) {
        Type cond = visit(ctx.expr());

        if (!isBoolean(cond)) {
            error(ctx, "If condition must be boolean.");
        }

        visitChildren(ctx);
        return null;
    }

    @Override
    public Type visitForStmt(SafeLangParser.ForStmtContext ctx) {
        // Validate the loop variable
        String id = ctx.ID().getText();

        if (!table.contains(id)) {
            error(ctx, "Variable not declared: " + id);
            return null;
        }

        Type varType = table.get(id).type();
        if (!isNumeric(varType)) {
            error(ctx, "For loop variable must be numeric.");
            return null;
        }

        // Validate from/to expressions
        Type fromType = visit(ctx.expr(0));
        Type toType   = visit(ctx.expr(1));

        if (fromType != null && !isNumeric(fromType)) {
            error(ctx, "For loop start expression must be numeric.");
        }

        if (toType != null && !isNumeric(toType)) {
            error(ctx, "For loop end expression must be numeric.");
        }

        // Visit the body
        visit(ctx.block());
        return null;
    }

    @Override
    public Type visitWhileStmt(SafeLangParser.WhileStmtContext ctx) {
        Type cond = visit(ctx.expr());

        if (!isBoolean(cond)) {
            error(ctx, "While condition must be boolean.");
        }

        visitChildren(ctx);
        return null;
    }

    @Override
    public Type visitUntilStmt(SafeLangParser.UntilStmtContext ctx) {
        Type cond = visit(ctx.expr());

        if (!isBoolean(cond)) {
            error(ctx, "Until condition must be boolean.");
        }

        visitChildren(ctx);
        return null;
    }

    @Override
    public Type visitAssertStmt(SafeLangParser.AssertStmtContext ctx) {
        Type cond = visit(ctx.expr());

        if (!isBoolean(cond)) {
            error(ctx, "Assert expression must be boolean.");
        }

        return null;
    }

    @Override
    public Type visitTryStmt(SafeLangParser.TryStmtContext ctx) {
        for (SafeLangParser.BlockContext block : ctx.block()) {
            visit(block);
        }
        return null;
    }

    @Override
    public Type visitFailStmt(SafeLangParser.FailStmtContext ctx) {
        return null;
    }

    @Override
    public Type visitRetryStmt(SafeLangParser.RetryStmtContext ctx) {
        return null;
    }

    @Override
    public Type visitUnitDefStmt(SafeLangParser.UnitDefStmtContext ctx) {
        String dimType = ctx.ID(0).getText();
        String unitName = ctx.ID(1).getText();
        Dimension dim = dimensionDefs.getOrDefault(dimType, Dimension.base(dimType));
        table.put(new VariableSymbol(unitName, new DimensionalType(dimType, dim)));
        if (ctx.ID().size() >= 3) {
            String suffix = ctx.ID(2).getText();
            table.put(new VariableSymbol(suffix, new DimensionalType(dimType, dim)));
        }
        visit(ctx.expr());
        return null;
    }

    @Override
    public Type visitPrefixDef(SafeLangParser.PrefixDefContext ctx) {
        String name = ctx.ID().getText();
        table.put(new VariableSymbol(name, new RealType()));
        visit(ctx.expr());
        return null;
    }

    private Dimension evalDimension(SafeLangParser.DimExprContext ctx) {
        if (ctx.ID() != null) {
            return dimensionDefs.get(ctx.ID().getText());
        }

        if (ctx.POW() != null) {
            Dimension base = evalDimension(ctx.dimExpr(0));
            int exp = Integer.parseInt(ctx.intLit().getText());
            return base.pow(exp);
        }

        Dimension left = evalDimension(ctx.dimExpr(0));
        Dimension right = evalDimension(ctx.dimExpr(1));

        if (ctx.MUL() != null) return left.multiply(right);
        return left.divide(right);
    }

    private String findDerivedType(Dimension dim) {
        for (Map.Entry<String, Dimension> e : dimensionDefs.entrySet()) {
            if (e.getValue().compatible(dim)) return e.getKey();
        }
        return null;
    }

    @Override
    public Type visitUseStmt(SafeLangParser.UseStmtContext ctx) {
        String fileName = ctx.STRING_LIT().getText();
        fileName = fileName.substring(1, fileName.length() - 1);

        try {
            CharStream input = CharStreams.fromFileName("../examples/" + fileName);
            SafeLangLexer lexer = new SafeLangLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            SafeLangParser parser = new SafeLangParser(tokens);
            visit(parser.program());
        } catch (Exception e) {
            error(ctx, "Could not load file: " + fileName);
        }

        return null;
    }
}