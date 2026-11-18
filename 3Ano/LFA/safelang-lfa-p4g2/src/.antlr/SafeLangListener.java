// Generated from /home/rafa/Documents/LFA/safelang-lfa-p4g2/src/SafeLang.g4 by ANTLR 4.13.1
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link SafeLangParser}.
 */
public interface SafeLangListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(SafeLangParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(SafeLangParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterStatement(SafeLangParser.StatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitStatement(SafeLangParser.StatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#useStmt}.
	 * @param ctx the parse tree
	 */
	void enterUseStmt(SafeLangParser.UseStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#useStmt}.
	 * @param ctx the parse tree
	 */
	void exitUseStmt(SafeLangParser.UseStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#prefixDef}.
	 * @param ctx the parse tree
	 */
	void enterPrefixDef(SafeLangParser.PrefixDefContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#prefixDef}.
	 * @param ctx the parse tree
	 */
	void exitPrefixDef(SafeLangParser.PrefixDefContext ctx);
	/**
	 * Enter a parse tree produced by the {@code baseTypeDef}
	 * labeled alternative in {@link SafeLangParser#typeDefStmt}.
	 * @param ctx the parse tree
	 */
	void enterBaseTypeDef(SafeLangParser.BaseTypeDefContext ctx);
	/**
	 * Exit a parse tree produced by the {@code baseTypeDef}
	 * labeled alternative in {@link SafeLangParser#typeDefStmt}.
	 * @param ctx the parse tree
	 */
	void exitBaseTypeDef(SafeLangParser.BaseTypeDefContext ctx);
	/**
	 * Enter a parse tree produced by the {@code derivedTypeDef}
	 * labeled alternative in {@link SafeLangParser#typeDefStmt}.
	 * @param ctx the parse tree
	 */
	void enterDerivedTypeDef(SafeLangParser.DerivedTypeDefContext ctx);
	/**
	 * Exit a parse tree produced by the {@code derivedTypeDef}
	 * labeled alternative in {@link SafeLangParser#typeDefStmt}.
	 * @param ctx the parse tree
	 */
	void exitDerivedTypeDef(SafeLangParser.DerivedTypeDefContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#numericBase}.
	 * @param ctx the parse tree
	 */
	void enterNumericBase(SafeLangParser.NumericBaseContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#numericBase}.
	 * @param ctx the parse tree
	 */
	void exitNumericBase(SafeLangParser.NumericBaseContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#dimExpr}.
	 * @param ctx the parse tree
	 */
	void enterDimExpr(SafeLangParser.DimExprContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#dimExpr}.
	 * @param ctx the parse tree
	 */
	void exitDimExpr(SafeLangParser.DimExprContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#unitDefStmt}.
	 * @param ctx the parse tree
	 */
	void enterUnitDefStmt(SafeLangParser.UnitDefStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#unitDefStmt}.
	 * @param ctx the parse tree
	 */
	void exitUnitDefStmt(SafeLangParser.UnitDefStmtContext ctx);
	/**
	 * Enter a parse tree produced by the {@code declOnly}
	 * labeled alternative in {@link SafeLangParser#varDeclStmt}.
	 * @param ctx the parse tree
	 */
	void enterDeclOnly(SafeLangParser.DeclOnlyContext ctx);
	/**
	 * Exit a parse tree produced by the {@code declOnly}
	 * labeled alternative in {@link SafeLangParser#varDeclStmt}.
	 * @param ctx the parse tree
	 */
	void exitDeclOnly(SafeLangParser.DeclOnlyContext ctx);
	/**
	 * Enter a parse tree produced by the {@code declAssign}
	 * labeled alternative in {@link SafeLangParser#varDeclStmt}.
	 * @param ctx the parse tree
	 */
	void enterDeclAssign(SafeLangParser.DeclAssignContext ctx);
	/**
	 * Exit a parse tree produced by the {@code declAssign}
	 * labeled alternative in {@link SafeLangParser#varDeclStmt}.
	 * @param ctx the parse tree
	 */
	void exitDeclAssign(SafeLangParser.DeclAssignContext ctx);
	/**
	 * Enter a parse tree produced by the {@code declAssignTry}
	 * labeled alternative in {@link SafeLangParser#varDeclStmt}.
	 * @param ctx the parse tree
	 */
	void enterDeclAssignTry(SafeLangParser.DeclAssignTryContext ctx);
	/**
	 * Exit a parse tree produced by the {@code declAssignTry}
	 * labeled alternative in {@link SafeLangParser#varDeclStmt}.
	 * @param ctx the parse tree
	 */
	void exitDeclAssignTry(SafeLangParser.DeclAssignTryContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#assignStmt}.
	 * @param ctx the parse tree
	 */
	void enterAssignStmt(SafeLangParser.AssignStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#assignStmt}.
	 * @param ctx the parse tree
	 */
	void exitAssignStmt(SafeLangParser.AssignStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#appendStmt}.
	 * @param ctx the parse tree
	 */
	void enterAppendStmt(SafeLangParser.AppendStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#appendStmt}.
	 * @param ctx the parse tree
	 */
	void exitAppendStmt(SafeLangParser.AppendStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#typeRef}.
	 * @param ctx the parse tree
	 */
	void enterTypeRef(SafeLangParser.TypeRefContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#typeRef}.
	 * @param ctx the parse tree
	 */
	void exitTypeRef(SafeLangParser.TypeRefContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#writeStmt}.
	 * @param ctx the parse tree
	 */
	void enterWriteStmt(SafeLangParser.WriteStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#writeStmt}.
	 * @param ctx the parse tree
	 */
	void exitWriteStmt(SafeLangParser.WriteStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#assertStmt}.
	 * @param ctx the parse tree
	 */
	void enterAssertStmt(SafeLangParser.AssertStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#assertStmt}.
	 * @param ctx the parse tree
	 */
	void exitAssertStmt(SafeLangParser.AssertStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#failStmt}.
	 * @param ctx the parse tree
	 */
	void enterFailStmt(SafeLangParser.FailStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#failStmt}.
	 * @param ctx the parse tree
	 */
	void exitFailStmt(SafeLangParser.FailStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#retryStmt}.
	 * @param ctx the parse tree
	 */
	void enterRetryStmt(SafeLangParser.RetryStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#retryStmt}.
	 * @param ctx the parse tree
	 */
	void exitRetryStmt(SafeLangParser.RetryStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#ifStmt}.
	 * @param ctx the parse tree
	 */
	void enterIfStmt(SafeLangParser.IfStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#ifStmt}.
	 * @param ctx the parse tree
	 */
	void exitIfStmt(SafeLangParser.IfStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#forStmt}.
	 * @param ctx the parse tree
	 */
	void enterForStmt(SafeLangParser.ForStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#forStmt}.
	 * @param ctx the parse tree
	 */
	void exitForStmt(SafeLangParser.ForStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#whileStmt}.
	 * @param ctx the parse tree
	 */
	void enterWhileStmt(SafeLangParser.WhileStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#whileStmt}.
	 * @param ctx the parse tree
	 */
	void exitWhileStmt(SafeLangParser.WhileStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#untilStmt}.
	 * @param ctx the parse tree
	 */
	void enterUntilStmt(SafeLangParser.UntilStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#untilStmt}.
	 * @param ctx the parse tree
	 */
	void exitUntilStmt(SafeLangParser.UntilStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#tryStmt}.
	 * @param ctx the parse tree
	 */
	void enterTryStmt(SafeLangParser.TryStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#tryStmt}.
	 * @param ctx the parse tree
	 */
	void exitTryStmt(SafeLangParser.TryStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#block}.
	 * @param ctx the parse tree
	 */
	void enterBlock(SafeLangParser.BlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#block}.
	 * @param ctx the parse tree
	 */
	void exitBlock(SafeLangParser.BlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#exprStmt}.
	 * @param ctx the parse tree
	 */
	void enterExprStmt(SafeLangParser.ExprStmtContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#exprStmt}.
	 * @param ctx the parse tree
	 */
	void exitExprStmt(SafeLangParser.ExprStmtContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprInt}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprInt(SafeLangParser.ExprIntContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprInt}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprInt(SafeLangParser.ExprIntContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprNot}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprNot(SafeLangParser.ExprNotContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprNot}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprNot(SafeLangParser.ExprNotContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprTypeConv}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprTypeConv(SafeLangParser.ExprTypeConvContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprTypeConv}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprTypeConv(SafeLangParser.ExprTypeConvContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprRead}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprRead(SafeLangParser.ExprReadContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprRead}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprRead(SafeLangParser.ExprReadContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprAddSub}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprAddSub(SafeLangParser.ExprAddSubContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprAddSub}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprAddSub(SafeLangParser.ExprAddSubContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprNewList}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprNewList(SafeLangParser.ExprNewListContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprNewList}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprNewList(SafeLangParser.ExprNewListContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprUnary}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprUnary(SafeLangParser.ExprUnaryContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprUnary}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprUnary(SafeLangParser.ExprUnaryContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprFormat}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprFormat(SafeLangParser.ExprFormatContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprFormat}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprFormat(SafeLangParser.ExprFormatContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprParen}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprParen(SafeLangParser.ExprParenContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprParen}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprParen(SafeLangParser.ExprParenContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprLength}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprLength(SafeLangParser.ExprLengthContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprLength}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprLength(SafeLangParser.ExprLengthContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprOr}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprOr(SafeLangParser.ExprOrContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprOr}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprOr(SafeLangParser.ExprOrContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprListAccess}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprListAccess(SafeLangParser.ExprListAccessContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprListAccess}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprListAccess(SafeLangParser.ExprListAccessContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprString}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprString(SafeLangParser.ExprStringContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprString}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprString(SafeLangParser.ExprStringContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprBool}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprBool(SafeLangParser.ExprBoolContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprBool}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprBool(SafeLangParser.ExprBoolContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprAnd}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprAnd(SafeLangParser.ExprAndContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprAnd}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprAnd(SafeLangParser.ExprAndContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprBuiltinConv}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprBuiltinConv(SafeLangParser.ExprBuiltinConvContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprBuiltinConv}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprBuiltinConv(SafeLangParser.ExprBuiltinConvContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprId}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprId(SafeLangParser.ExprIdContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprId}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprId(SafeLangParser.ExprIdContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprPow}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprPow(SafeLangParser.ExprPowContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprPow}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprPow(SafeLangParser.ExprPowContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprReal}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprReal(SafeLangParser.ExprRealContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprReal}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprReal(SafeLangParser.ExprRealContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprMulDiv}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprMulDiv(SafeLangParser.ExprMulDivContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprMulDiv}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprMulDiv(SafeLangParser.ExprMulDivContext ctx);
	/**
	 * Enter a parse tree produced by the {@code exprRel}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExprRel(SafeLangParser.ExprRelContext ctx);
	/**
	 * Exit a parse tree produced by the {@code exprRel}
	 * labeled alternative in {@link SafeLangParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExprRel(SafeLangParser.ExprRelContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#intLit}.
	 * @param ctx the parse tree
	 */
	void enterIntLit(SafeLangParser.IntLitContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#intLit}.
	 * @param ctx the parse tree
	 */
	void exitIntLit(SafeLangParser.IntLitContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#realLit}.
	 * @param ctx the parse tree
	 */
	void enterRealLit(SafeLangParser.RealLitContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#realLit}.
	 * @param ctx the parse tree
	 */
	void exitRealLit(SafeLangParser.RealLitContext ctx);
	/**
	 * Enter a parse tree produced by {@link SafeLangParser#exprList}.
	 * @param ctx the parse tree
	 */
	void enterExprList(SafeLangParser.ExprListContext ctx);
	/**
	 * Exit a parse tree produced by {@link SafeLangParser#exprList}.
	 * @param ctx the parse tree
	 */
	void exitExprList(SafeLangParser.ExprListContext ctx);
}