import org.antlr.v4.runtime.tree.RuleNode;
import org.stringtemplate.v4.*;

import java.util.HashMap;
import java.util.Map;


public class CodeGenVisitor extends SafeLangBaseVisitor<ST> {

    // ── StringTemplate group loaded from safelang.stg ─────────────────────────
    private final STGroup templates;
    private final String basePath;


    // Operator mapping: SafeLang token text → Python operator
    private static final Map<String, String> OP_MAP = new HashMap<>();
    static {
        OP_MAP.put("=",   "==");
        OP_MAP.put("<>",  "!=");
        OP_MAP.put("and", "and");
        OP_MAP.put("or",  "or");
        OP_MAP.put("not", "not");
        OP_MAP.put("+",   "+");
        OP_MAP.put("-",   "-");
        OP_MAP.put("*",   "*");
        OP_MAP.put("/",   "/");
        OP_MAP.put("^",   "**");
    }

    public CodeGenVisitor(String basePath) {
        this.basePath = basePath;
        templates = new STGroupFile("safelang.stg");
    }

    public CodeGenVisitor() {
        this(".");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private ST get(String name) {
        return templates.getInstanceOf(name);
    }

    /** Translate a SafeLang operator token to its Python equivalent. */
    private String mapOp(String token) {
        return OP_MAP.getOrDefault(token, token);
    }

    private static final java.util.Set<String> PY_KEYWORDS = new java.util.HashSet<>(
        java.util.Arrays.asList(
            "False","None","True","and","as","assert","async","await",
            "break","class","continue","def","del","elif","else","except",
            "finally","for","from","global","if","import","in","is",
            "lambda","nonlocal","not","or","pass","raise","return",
            "try","while","with","yield"
        )
    );

    private String safeUnitName(String name) {
        return PY_KEYWORDS.contains(name) ? name + "_" : name;
    }

    // ── program ───────────────────────────────────────────────────────────────

    @Override
    public ST visitProgram(SafeLangParser.ProgramContext ctx) {
        ST module = get("module");
        // _SLRetry sentinel — must be the very first statement so that
        // retryStmt / tryStmt can reference it everywhere below.
        module.add("stats", "class _SLRetry(Exception):\n    pass");

        for (SafeLangParser.StatementContext s : ctx.statement()) {
            ST st = visit(s);
            if (st != null) module.add("stats", st);
        }
        return module;
    }

    // ── statement — delegate to whichever child rule matched ──────────────────

    @Override
    public ST visitStatement(SafeLangParser.StatementContext ctx) {
        return visitChildren(ctx);
    }

    // ── use "file.sl" — handled at pre-processing; nothing to emit ────────────

    @Override
    public ST visitUseStmt(SafeLangParser.UseStmtContext ctx) {
        String raw = ctx.STRING_LIT().getText();
        String filename = raw.substring(1, raw.length() - 1); // strip quotes

        java.io.File f = new java.io.File(basePath, filename);
        if (!f.exists()) {  
            System.err.println("Warning: included file not found: " + filename);
            return null;
        }

        try {
            org.antlr.v4.runtime.CharStream cs =
                org.antlr.v4.runtime.CharStreams.fromFileName(f.getAbsolutePath());
            SafeLangLexer lexer = new SafeLangLexer(cs);
            SafeLangParser parser = new SafeLangParser(
                new org.antlr.v4.runtime.CommonTokenStream(lexer));
            SafeLangParser.ProgramContext included = parser.program();

            ST block = get("stmtBlock");
            CodeGenVisitor sub = new CodeGenVisitor(f.getParent());
            for (SafeLangParser.StatementContext s : included.statement()) {
                ST st = sub.visit(s);
                if (st != null) block.add("stats", st);
            }
            return block;
        } catch (Exception e) {
            System.err.println("Warning: could not process use file: " + filename);
            return null;
        }
    }

    // ── type / unit / prefix definitions — no Python output needed ───────────

    @Override
    public ST visitBaseTypeDef(SafeLangParser.BaseTypeDefContext ctx) {
        if (ctx.ID().size() < 2) return null;

        String unitName   = safeUnitName(ctx.ID(1).getText());
        String suffixName = ctx.ID().size() >= 3 ? safeUnitName(ctx.ID(2).getText()) : null;

        ST st = get("unitConst");
        st.add("name", unitName);
        if (suffixName != null) st.add("suffix", suffixName);

        if (suffixName != null) {
            ST st2 = get("unitConst");
            st2.add("name", suffixName);
            st2.add("suffix", suffixName);  // suffix refers to itself

            ST combo = get("twoStats");
            combo.add("s1", st);
            combo.add("s2", st2);
            return combo;
        }
        return st;
    }
    @Override public ST visitDerivedTypeDef(SafeLangParser.DerivedTypeDefContext ctx) { return null; }

    @Override
    public ST visitUnitDefStmt(SafeLangParser.UnitDefStmtContext ctx) {
        // unit Length [inch,in] := 0.0254*meter;
        // ctx.ID(0) = dimension name (Length) — not needed at runtime
        // ctx.ID(1) = unit name  (inch)
        // ctx.ID(2) = suffix     (in)  — optional
        ST st = get("unitDef");
        st.add("name", safeUnitName(ctx.ID(1).getText()));
        if (ctx.ID().size() >= 3) {
            st.add("suffix", safeUnitName(ctx.ID(2).getText()));
        }
        st.add("expr", visit(ctx.expr()));
        return st;
    }

    @Override public ST visitPrefixDef(SafeLangParser.PrefixDefContext ctx)           { return null; }

    // ── Variable declarations ─────────────────────────────────────────────────

    @Override
    public ST visitDeclOnly(SafeLangParser.DeclOnlyContext ctx) {
        ST st = get("declOnly");
        st.add("var", ctx.ID().getText());
        return st;
    }

    @Override
    public ST visitDeclAssign(SafeLangParser.DeclAssignContext ctx) {
        ST st = get("declAssign");
        st.add("var",  ctx.ID().getText());
        st.add("expr", visit(ctx.expr()));
        return st;
    }

    @Override
    public ST visitDeclAssignTry(SafeLangParser.DeclAssignTryContext ctx) {
        ST st = get("assignTry");
        st.add("var",  ctx.ID().getText());
        st.add("expr", visit(ctx.expr()));
        st.add("line", ctx.getStart().getLine());
        return st;
    }

    // ── Assignments ───────────────────────────────────────────────────────────

    @Override
    public ST visitAssignStmt(SafeLangParser.AssignStmtContext ctx) {
        boolean isTry = ctx.ASSIGNQ() != null;
        ST st = isTry ? get("assignTry") : get("assign");
        st.add("var",  ctx.ID().getText());
        st.add("expr", visit(ctx.expr()));
        if (isTry) st.add("line", ctx.getStart().getLine());
        return st;
    }

    // ── append expr >> listVar ────────────────────────────────────────────────

    @Override
    public ST visitAppendStmt(SafeLangParser.AppendStmtContext ctx) {
        ST st = get("appendStmt");
        st.add("expr", visit(ctx.expr()));
        st.add("var",  ctx.ID().getText());
        return st;
    }

    // ── write / writeln ───────────────────────────────────────────────────────

    @Override
    public ST visitWriteStmt(SafeLangParser.WriteStmtContext ctx) {
        boolean isLn = ctx.WRITELN() != null;
        ST st = get(isLn ? "writeln" : "write");
        if (ctx.exprList() != null) {
            for (SafeLangParser.ExprContext e : ctx.exprList().expr()) {
                st.add("args", visit(e));
            }
        }
        return st;
    }

    // ── assert ────────────────────────────────────────────────────────────────

    @Override
    public ST visitAssertStmt(SafeLangParser.AssertStmtContext ctx) {
        ST st = get("assertStmt");
        st.add("expr", visit(ctx.expr()));
        return st;
    }

    // ── fail / retry ──────────────────────────────────────────────────────────

    @Override
    public ST visitFailStmt(SafeLangParser.FailStmtContext ctx) {
        return get("failStmt");
    }

    @Override
    public ST visitRetryStmt(SafeLangParser.RetryStmtContext ctx) {
        return get("retryStmt");
    }

    // ── if / then / else / end ────────────────────────────────────────────────

    @Override
    public ST visitIfStmt(SafeLangParser.IfStmtContext ctx) {
        ST st = get("ifStmt");
        st.add("cond", visit(ctx.expr()));
        // block(0) = then-block, block(1) = else-block (optional)
        for (SafeLangParser.StatementContext s : ctx.block(0).statement()) {
            ST child = visit(s);
            if (child != null) st.add("then", child);
        }
        if (ctx.block().size() > 1) {
            for (SafeLangParser.StatementContext s : ctx.block(1).statement()) {
                ST child = visit(s);
                if (child != null) st.add("else_", child);
            }
        }
        return st;
    }

    // ── for i := from to to do … end ─────────────────────────────────────────

    @Override
    public ST visitForStmt(SafeLangParser.ForStmtContext ctx) {
        ST st = get("forStmt");
        st.add("var",  ctx.ID().getText());
        st.add("from", visit(ctx.expr(0)));
        st.add("to",   visit(ctx.expr(1)));
        for (SafeLangParser.StatementContext s : ctx.block().statement()) {
            ST child = visit(s);
            if (child != null) st.add("body", child);
        }
        return st;
    }

    // ── while … do … end ─────────────────────────────────────────────────────

    @Override
    public ST visitWhileStmt(SafeLangParser.WhileStmtContext ctx) {
        ST st = get("whileStmt");
        st.add("cond", visit(ctx.expr()));
        for (SafeLangParser.StatementContext s : ctx.block().statement()) {
            ST child = visit(s);
            if (child != null) st.add("body", child);
        }
        return st;
    }

    // ── until … do … end (condition negated) ─────────────────────────────────

    @Override
    public ST visitUntilStmt(SafeLangParser.UntilStmtContext ctx) {
        ST st = get("untilStmt");
        st.add("cond", visit(ctx.expr()));
        for (SafeLangParser.StatementContext s : ctx.block().statement()) {
            ST child = visit(s);
            if (child != null) st.add("body", child);
        }
        return st;
    }

    // ── try … rescue … end ───────────────────────────────────────────────────

    @Override
    public ST visitTryStmt(SafeLangParser.TryStmtContext ctx) {
        ST st = get("tryStmt");
        for (SafeLangParser.StatementContext s : ctx.block(0).statement()) {
            ST child = visit(s);
            if (child != null) st.add("body", child);
        }
        if (ctx.block().size() > 1) {
            for (SafeLangParser.StatementContext s : ctx.block(1).statement()) {
                ST child = visit(s);
                if (child != null) st.add("rescue", child);
            }
        }
        return st;
    }

    // ── exprStmt (standalone expression used as a statement) ─────────────────

    @Override
    public ST visitExprStmt(SafeLangParser.ExprStmtContext ctx) {
        return visit(ctx.expr());
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  EXPRESSIONS
    // ═════════════════════════════════════════════════════════════════════════

    // ── boolean binary ────────────────────────────────────────────────────────

    @Override
    public ST visitExprOr(SafeLangParser.ExprOrContext ctx) {
        ST st = get("binOp");
        st.add("e1", visit(ctx.expr(0)));
        st.add("op", "or");
        st.add("e2", visit(ctx.expr(1)));
        return st;
    }

    @Override
    public ST visitExprAnd(SafeLangParser.ExprAndContext ctx) {
        ST st = get("binOp");
        st.add("e1", visit(ctx.expr(0)));
        st.add("op", "and");
        st.add("e2", visit(ctx.expr(1)));
        return st;
    }

    @Override
    public ST visitExprNot(SafeLangParser.ExprNotContext ctx) {
        ST st = get("unaryOp");
        st.add("op", "not ");
        st.add("e",  visit(ctx.expr()));
        return st;
    }

    // ── relational ────────────────────────────────────────────────────────────
    // mapOp converts SafeLang '=' → '==' and '<>' → '!='

    @Override
    public ST visitExprRel(SafeLangParser.ExprRelContext ctx) {
        ST st = get("relOp");
        st.add("e1", visit(ctx.expr(0)));
        st.add("op", mapOp(ctx.getChild(1).getText()));
        st.add("e2", visit(ctx.expr(1)));
        return st;
    }

    // ── arithmetic ────────────────────────────────────────────────────────────

    @Override
    public ST visitExprAddSub(SafeLangParser.ExprAddSubContext ctx) {
        ST st = get("binOp");
        st.add("e1", visit(ctx.expr(0)));
        st.add("op", ctx.getChild(1).getText());
        st.add("e2", visit(ctx.expr(1)));
        return st;
    }

    @Override
    public ST visitExprMulDiv(SafeLangParser.ExprMulDivContext ctx) {
        String op = ctx.getChild(1).getText();
        if (op.equals("//")) {
            // integer division
            ST st = get("idiv");
            st.add("e1", visit(ctx.expr(0)));
            st.add("e2", visit(ctx.expr(1)));
            return st;
        } else if (op.equals("\\\\")) {
            // integer remainder
            ST st = get("imod");
            st.add("e1", visit(ctx.expr(0)));
            st.add("e2", visit(ctx.expr(1)));
            return st;
        } else {
            // * or /
            ST st = get("binOp");
            st.add("e1", visit(ctx.expr(0)));
            st.add("op", op);
            st.add("e2", visit(ctx.expr(1)));
            return st;
        }
    }

    @Override
    public ST visitExprPow(SafeLangParser.ExprPowContext ctx) {
        ST st = get("powOp");
        st.add("e1", visit(ctx.expr(0)));
        st.add("e2", visit(ctx.expr(1)));
        return st;
    }

    // ── unary minus / plus ────────────────────────────────────────────────────

    @Override
    public ST visitExprUnary(SafeLangParser.ExprUnaryContext ctx) {
        ST st = get("unaryOp");
        st.add("op", ctx.getChild(0).getText());
        st.add("e",  visit(ctx.expr()));
        return st;
    }

    // ── parenthesised expression ──────────────────────────────────────────────

    @Override
    public ST visitExprParen(SafeLangParser.ExprParenContext ctx) {
        ST st = get("parenExpr");
        st.add("e", visit(ctx.expr()));
        return st;
    }

    // ── built-in type conversions: integer(x), real(x), string(x), boolean(x) ─

    @Override
    public ST visitExprBuiltinConv(SafeLangParser.ExprBuiltinConvContext ctx) {
        String kw = ctx.getChild(0).getText();
        ST inner = visit(ctx.expr());
        ST st;
        switch (kw) {
            case "integer": st = get("convInt");    break;
            case "real":    st = get("convReal");   break;
            case "string":  st = get("convString"); break;
            case "boolean": st = get("convBool");   break;
            default:        st = get("convInt");    break;
        }
        st.add("e", inner);
        return st;
    }

    // ── user-defined type cast: Int8(x), NMEC(x), … ─────────────────────────

    @Override
    public ST visitExprTypeConv(SafeLangParser.ExprTypeConvContext ctx) {
        ST st = get("typeConv");
        st.add("type", ctx.getChild(0).getText()); // type name is the first child token
        st.add("e",    visit(ctx.expr()));
        return st;
    }

    // ── format(expr, width [, justify]) ──────────────────────────────────────

    @Override
    public ST visitExprFormat(SafeLangParser.ExprFormatContext ctx) {
        ST st = get("formatExpr");
        st.add("e",     visit(ctx.expr(0)));
        st.add("width", visit(ctx.expr(1)));
        if (ctx.STRING_LIT() != null) {
            st.add("justify", ctx.STRING_LIT().getText());
        }
        return st;
    }

    // ── read "prompt" ─────────────────────────────────────────────────────────

    @Override
    public ST visitExprRead(SafeLangParser.ExprReadContext ctx) {
        ST st = get("readExpr");
        st.add("prompt", ctx.STRING_LIT().getText());
        return st;
    }

    // ── new list[T] ───────────────────────────────────────────────────────────

    @Override
    public ST visitExprNewList(SafeLangParser.ExprNewListContext ctx) {
        return get("newList");
    }

    // ── length(expr) ──────────────────────────────────────────────────────────

    @Override
    public ST visitExprLength(SafeLangParser.ExprLengthContext ctx) {
        ST st = get("lengthExpr");
        st.add("e", visit(ctx.expr()));
        return st;
    }

    // ── list[i]  (1-based index) ──────────────────────────────────────────────

    @Override
    public ST visitExprListAccess(SafeLangParser.ExprListAccessContext ctx) {
        ST st = get("listAccess");
        st.add("id", ctx.ID().getText());
        st.add("i",  visit(ctx.expr()));
        return st;
    }

    // ── Literals ──────────────────────────────────────────────────────────────

    @Override
    public ST visitExprInt(SafeLangParser.ExprIntContext ctx) {
        ST st = get("intLit");
        // Use getText() directly; avoids dependence on whether the grammar
        // has an intLit sub-rule with INT_NUMBER or not.
        st.add("v", ctx.getText());
        return st;
    }

    @Override
    public ST visitExprReal(SafeLangParser.ExprRealContext ctx) {
        ST st = get("realLit");
        st.add("v", ctx.getText());
        return st;
    }

    @Override
    public ST visitExprString(SafeLangParser.ExprStringContext ctx) {
        ST st = get("strLit");
        st.add("v", ctx.getText());
        return st;
    }

    @Override
    public ST visitExprBool(SafeLangParser.ExprBoolContext ctx) {
        ST st = get("boolLit");
        // Pass "true" for true, null for false (ST renders the conditional)
        st.add("v", ctx.getText().equals("true") ? "true" : null);
        return st;
    }

    @Override
    public ST visitExprId(SafeLangParser.ExprIdContext ctx) {
        ST st = get("idExpr");
        st.add("v", ctx.ID().getText());
        return st;
    }

    // ── Fallback: visit all children, return the last non-null ST ────────────
    // This handles any grammar rule not explicitly overridden above.
    @Override
    public ST visitChildren(RuleNode node) {
        ST last = null;
        for (int i = 0; i < node.getChildCount(); i++) {
            ST child = visit(node.getChild(i));
            if (child != null) last = child;
        }
        return last;
    }
}