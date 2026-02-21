import java.util.ArrayList;
import java.util.List;

public class Syntax {
	LexToken tokens[];
	SyntaxNode[] children = new SyntaxNode[12];
	int currentIndex = 0;
	int currentType;
	int currentLineNum;
	int currentOffset;
	String currentToken;
	List<SyntaxError> errors = new ArrayList<>();

	//Parses factors.
	SyntaxNode parseFactor(){
		//Check if number:
		if (acceptType(currentType, LexToken.LITERAL_NUMBER)) {
			SyntaxNode factorNode = new SyntaxNode(SyntaxNode.NUMBER, currentLineNum, currentOffset, currentToken);
			advance();
			
			return factorNode;
		}

		//Check if identifier:
		if (acceptType(currentType, LexToken.IDENTIFIER)) {
			SyntaxNode factorNode = new SyntaxNode(SyntaxNode.IDENTIFIER, currentLineNum, currentOffset, currentToken);
			advance();

			return factorNode;
		}

		//Handle opening brackets.
		if (currentToken.equals("(")) {
			acceptTerminal("(");
			SyntaxNode expressionNode = parseExpression();
			//Handle closing brackets.
			acceptTerminal(")");
			SyntaxNode factorNode = new SyntaxNode(SyntaxNode.FACTOR, currentLineNum, currentOffset, "");
			
			factorNode.children = new SyntaxNode[]{expressionNode};
			return factorNode;
		}
		//Erroneous input.
		syntaxError("Expected: NUMBER or IDENTIFIER, instead got: " +currentToken);		
		return new SyntaxNode(SyntaxNode.UNKNOWN, currentLineNum, currentOffset, currentToken);
	}

	//Parses terms.
	SyntaxNode parseTerm(){
		//First node of equation.
		SyntaxNode firstNode = parseFactor();

		while (currentToken.equals("*") || currentToken.equals("/")) {
			//Handle *:
			if (currentToken.equals("*")) {
				SyntaxNode syntaxNode = acceptTerminal("*");
				//Last node of equation.
				SyntaxNode lastNode = parseFactor();
				syntaxNode.children = new SyntaxNode[]{firstNode, lastNode};
				firstNode = syntaxNode;
				//Erroneous input.
				if (lastNode.type == SyntaxNode.UNKNOWN) {
					syntaxError("Expected: FACTOR, instead got: " +currentToken);		
				}
			}
			//Handle /:
			else if (currentToken.equals("/")) {
				SyntaxNode symbolNode = acceptTerminal("/");
				SyntaxNode lastNode = parseFactor();
				symbolNode.children = new SyntaxNode[]{firstNode, lastNode};
				firstNode = symbolNode;
				//Erroneous input.
				if (lastNode.type == SyntaxNode.UNKNOWN) {
					syntaxError("Expected: FACTOR, instead got: " +currentType);		
				}
			}
		}

		return firstNode;
	}

	//Parses maths operations.
	SyntaxNode parseMath(){
		//First term of equation.
		SyntaxNode firstNode = parseTerm();

		while (currentToken.equals("+") || currentToken.equals("-")) { 
			//Set + or - as symbolNode:
			if (currentToken.equals("+")) {
				SyntaxNode symbolNode = acceptTerminal("+");
				//Last node of equation.
				SyntaxNode lastNode = parseTerm();
				symbolNode.children = new SyntaxNode[]{firstNode, lastNode};
				firstNode = symbolNode;

				//Erroneous input.
				if (lastNode.type == SyntaxNode.UNKNOWN) {
					syntaxError("Expected: TERM, instead got: " +currentToken);		
				}
			}
			else if (currentToken.equals("-")){
				SyntaxNode symbolNode = acceptTerminal("-");
				SyntaxNode lastNode = parseTerm();
				symbolNode.children = new SyntaxNode[]{firstNode, lastNode};
				firstNode = symbolNode;

				if (lastNode.type == SyntaxNode.UNKNOWN) {
					syntaxError("Expected: TERM, instead got: " +currentToken);		
				}
			}
		}

		return firstNode;
	}

	//Parses comparisons.
	SyntaxNode parseComparison(){
		SyntaxNode compareNode = acceptTerminal("==");

		if (compareNode != null) {
			//Handle opening brackets.
			if (currentToken.equals("(")) {
				acceptTerminal("(");
				
			}
			else {
				syntaxError("Expected: ( at " +currentLineNum + "Instead got: "  +currentToken);
			}

			//Expression in comparison.
			SyntaxNode expressionNode = parseExpression();

			//Handle commas.
			if (currentToken.equals(",")) {
				acceptTerminal(",");
			}
			else {
				syntaxError("Expected: Expression at " +currentLineNum + "Instead got: "  +currentToken);
			}

			//Second expression in the comparison.
			SyntaxNode expressionNode2 = parseExpression();
			
			//Handle closing brackets.
			if (currentToken.equals(")")) {
				acceptTerminal(")");
			}
			else {
				syntaxError("Expected: ) at " +currentLineNum + "Instead got: "  +currentToken);
			}
			compareNode.children = new SyntaxNode[]{expressionNode, expressionNode2};
			return compareNode;
		}
		//Erroneous input.
		syntaxError("Invalid COMPARISON at " +currentLineNum +"Token: " +currentToken);		
		return new SyntaxNode(SyntaxNode.UNKNOWN, currentLineNum, currentOffset, currentToken);
	}

	//Parses expressions.
	SyntaxNode parseExpression(){
		//Works out whether to parse a comparison or maths.
		if (currentToken.equals("==")) {
			return parseComparison();
		}
		else{
			return parseMath();
		}
	}

	//Parses scopes.
	SyntaxNode parseScope(){
		// If current token is an open brace it is accepted and a statement list is parsed.
		if (currentToken.equals("{")){
			acceptTerminal("{");
			
		}
		else {
			syntaxError("Expected: { at " +currentLineNum + "Instead got: "  +currentToken);
		}
		
		//Statement list inside the scope.
		SyntaxNode statementListNode = parseStatementList();

		//Handle closing braces (end of scope).
		if (currentToken.equals("}")) {
			acceptTerminal("}");
			SyntaxNode scopeNode = new SyntaxNode(SyntaxNode.SCOPE, currentLineNum, currentOffset, "{}");
			
			scopeNode.children = new SyntaxNode[]{statementListNode};
			return scopeNode;
		}
		//Scope errors:
		else {
			syntaxError("Expected: } at " +currentLineNum + "Instead got: "  +currentToken);
		}
		//Erroneous input.
		syntaxError("Invalid SCOPE at " +currentLineNum +"Token: " +currentToken);		
		return new SyntaxNode(SyntaxNode.UNKNOWN, currentLineNum, currentOffset, currentToken);	
	}

	//Parses while.
	SyntaxNode parseWhile(){
		SyntaxNode whileNode = acceptTerminal("while");

		if (whileNode != null) {
			//Handle opening brackets.
			if (currentToken.equals("(")) {
				acceptTerminal("(");
			}
			else {
				syntaxError("Expected: ( at " +currentLineNum + "Instead got: "  +currentToken);
			}
			
			//Expression in the while.
			SyntaxNode expressionNode = parseExpression();

			//Handle closing brackets.
			if (currentToken.equals(")")) {
				acceptTerminal(")");
			}
			else {
				syntaxError("Expected: ) at " +currentLineNum + "Instead got: "  +currentToken);
			}
			
			//Create scope for inside the while.
			SyntaxNode scopeNode = parseScope();
			whileNode.children = new SyntaxNode[]{expressionNode, scopeNode};
			
			return whileNode;
		}

		//Erroneous input.
		syntaxError("Invalid WHILE at " +currentLineNum +"Token: " +currentToken);		
		return new SyntaxNode(SyntaxNode.UNKNOWN, currentLineNum, currentOffset, currentToken);			
	}
	
	//Parses if.
	SyntaxNode parseIf(){
		SyntaxNode ifNode = acceptTerminal("if");

		if (ifNode != null) {
			//Handle opening brackets of if statement.
			if(currentToken.equals("(")) {
				acceptTerminal("(");
			}
			else {
				syntaxError("Expected: ( at " +currentLineNum + "Instead got: "  +currentToken);
			}

			//Expression in the if statement.
			SyntaxNode expressionNode = parseExpression();

			//Handle closing brackets of if statement.
			if (currentToken.equals(")")) {
				acceptTerminal(")");
			}
			else {
				syntaxError("Expected: ) at " +currentLineNum + "Instead got: "  +currentToken);
			}
			
			//Scope for inside the if statement.
			SyntaxNode scopeNode = parseScope();

			//Handle else:
			if (currentToken.equals("else")) {
				acceptTerminal("else");
				//Create scope for inside else statement.
				SyntaxNode scopeNode2 = parseScope();

				ifNode.children = new SyntaxNode[]{expressionNode, scopeNode, scopeNode2};
				return ifNode;
			}
			else {
				ifNode.children = new SyntaxNode[]{expressionNode, scopeNode};
			}
			return ifNode;
		}
		//Erroneous input.
		syntaxError("Invalid IF at " +currentLineNum +"Token: " +currentToken);		
		return new SyntaxNode(SyntaxNode.UNKNOWN, currentLineNum, currentOffset, currentToken);		
	}

	//Parses assignments.
	SyntaxNode parseAssignment(){
		if (currentType == LexToken.IDENTIFIER) {
			SyntaxNode factorNode = parseFactor();
			SyntaxNode assignNode = acceptTerminal("=");
			//Executes when there is an assignment.
			if (assignNode != null) {
				SyntaxNode expressionNode;
				//Handles strings.
				if (currentType == LexToken.LITERAL_STRING) {
					SyntaxNode stringNode = new SyntaxNode(SyntaxNode.STRING, currentLineNum, currentOffset, currentToken);
					advance();
					//Set children for the assignment node, variable and string value.
					assignNode.children = new SyntaxNode[]{factorNode, stringNode};

					return assignNode;
				}
				//Handle expressions.
				else {
					expressionNode = parseExpression();
					
				}

				assignNode.children = new SyntaxNode[]{factorNode, expressionNode};
				return assignNode;
			}
		}
		//Erroneous input.
		syntaxError("Invalid ASSIGNMENT at " +currentLineNum +"Token: " +currentToken);		
		return new SyntaxNode(SyntaxNode.UNKNOWN, currentLineNum, currentOffset, currentToken);	
	}

	//Parses declarations.
	SyntaxNode parseDeclaration(){
		//Ensure a type exists.
		if (currentType == LexToken.TYPE_NAME) {
			SyntaxNode nameToken = new SyntaxNode(SyntaxNode.TYPE_NAME, currentLineNum, currentOffset, currentToken);
			advance();
			//Check if current node is an identifier.
			if (currentType == LexToken.IDENTIFIER){
				SyntaxNode identifierNode = new SyntaxNode(SyntaxNode.IDENTIFIER, currentLineNum, currentOffset, currentToken);
				advance();
				SyntaxNode assignNode = acceptTerminal("=");
				//This section executes when there is an assignment.
				if (assignNode != null) {
					//Check if current node is a string.
					if (currentType == LexToken.LITERAL_STRING) {
						SyntaxNode stringNode = new SyntaxNode(SyntaxNode.STRING, currentLineNum, currentOffset, currentToken);
						SyntaxNode declarationNode = new SyntaxNode(SyntaxNode.DECLARE, currentLineNum, currentOffset, "");
						advance();

						declarationNode.children = new SyntaxNode[]{nameToken, identifierNode, stringNode};
						return declarationNode;
					}
					//Otherwhise its an expression.
					else{
						SyntaxNode expressionNode = parseExpression();
						SyntaxNode declarationNode = new SyntaxNode(SyntaxNode.DECLARE, currentLineNum, currentOffset, "");

						declarationNode.children = new SyntaxNode[]{nameToken,identifierNode, expressionNode};
						return declarationNode;
					}

				}
				//Declaration with no assignment.
				else {
					SyntaxNode declarationNode = new SyntaxNode(SyntaxNode.DECLARE, currentLineNum, currentOffset, "");

					declarationNode.children = new SyntaxNode[]{nameToken, identifierNode};
					return declarationNode;
				}
			}
		}
		//Erroneous input.
		syntaxError("Invalid DECLARATION at " +currentLineNum +"Token: " +currentToken);		
		return new SyntaxNode(SyntaxNode.UNKNOWN, currentLineNum, currentOffset, currentToken);	
	}

	//Parses statements.
	SyntaxNode parseStatement(){
		SyntaxNode statementNode = new SyntaxNode(SyntaxNode.STATEMENT, currentLineNum, currentOffset, "");
		//Check the token and add a node for that token:
		if (currentToken.equals("if")) {
			SyntaxNode ifNode = parseIf();

			statementNode.children = new SyntaxNode[]{ifNode};
			return statementNode;
		}

		if (currentToken.equals("while")) {
			SyntaxNode whileNode = parseWhile();

			statementNode.children = new SyntaxNode[]{whileNode};
			return statementNode;
		}
		//Check the type and add a node for that type:
		if (acceptType(currentType, LexToken.TYPE_NAME)) {
			SyntaxNode declarationNode = parseDeclaration();

			statementNode.children = new SyntaxNode[]{declarationNode};
			return statementNode;
		}
		else if (acceptType(currentType, LexToken.IDENTIFIER)) {
			SyntaxNode assignmentNode = parseAssignment();

			statementNode.children = new SyntaxNode[]{assignmentNode};
			return statementNode;
		}

		syntaxError("Invalid STATEMENT at " +currentLineNum +"Token: " +currentToken);	
		SyntaxNode errorNode = new SyntaxNode(SyntaxNode.UNKNOWN, currentLineNum, currentOffset, currentToken);	
		statementNode.children = new SyntaxNode[]{errorNode};
    	return statementNode;		
	}

	//Parses statement lists
	SyntaxNode parseStatementList(){
		SyntaxNode statementListNode = new SyntaxNode(SyntaxNode.STATEMENT_LIST, currentLineNum, currentOffset, "");
		//Holds each statement.
		List<SyntaxNode> statements = new ArrayList<>();

		while (acceptType(currentType, LexToken.IDENTIFIER) || acceptType(currentType, LexToken.TYPE_NAME) || 
		currentToken.equals("if") || currentToken.equals("while")) {
			//Add statement to list of statements.
			SyntaxNode statementNode = parseStatement();
			statements.add(statementNode);

			SyntaxNode child = statementNode.children[0];
			//Check if end of statement list.
			if (child.type != SyntaxNode.IF && child.type != SyntaxNode.WHILE && child.type != SyntaxNode.SCOPE) {
				if (currentToken.equals(";")) {
					acceptTerminal(";");
				}
				else {
					syntaxError("Expected ; at " +currentLineNum +"Token: " +currentToken);
				}	
			}
		}
		//Returns the statement list.
		statementListNode.children = statements.toArray(new SyntaxNode[0]);
		return statementListNode;
	}

	//Parses program.
	SyntaxNode parseProgram(){
		SyntaxNode programNode = new SyntaxNode(SyntaxNode.PROGRAM, currentLineNum, currentOffset, "");
		SyntaxNode statementListNode = parseStatementList();

		programNode.children = new SyntaxNode[]{statementListNode};
		return programNode;
	}

	//Updates all values for current token.
	void updateVals(){
		if (tokens != null && tokens.length > 0){
			currentType = tokens[currentIndex].type;
			currentLineNum = tokens[currentIndex].lineNumber;
			currentOffset = tokens[currentIndex].characterOffset;
			currentToken = tokens[currentIndex].token;
		}
		else {
			currentToken = "";
			currentType = LexToken.UNKNOWN;
			currentLineNum = 0;
			currentOffset = 0;
		}
	}

	//Prints syntax tree recursively.
	static void printSyntaxTree(SyntaxNode node, int indent) {
		//Adds indents.
		for (int i = 0; i < indent; i++){
			System.out.print("  ");
		}	

		System.out.println(node.toString());
		
		//If there are more children then traverse.
		if (node.children != null){
			for (int i = 0; i < node.children.length; i++) {
				SyntaxNode childNode = node.children[i];
				if (childNode != null) {
					printSyntaxTree(childNode, indent+1);;
				}
			}
		}
	}

	//Handles each terminal case.
	SyntaxNode acceptTerminal(String expectedToken) {
		if (expectedToken.equals("(") && currentToken.equals(expectedToken)){
			advance();
			return null;
		}
		else if (expectedToken.equals(")") && currentToken.equals(expectedToken)){
			advance();
			return null;
		}
		else if (expectedToken.equals("*") && currentToken.equals(expectedToken)) {
			SyntaxNode node = new SyntaxNode(SyntaxNode.TERM_MULTIPLY, currentLineNum, currentOffset, currentToken);
			advance();
			return node;
		}
		else if (expectedToken.equals("/") && currentToken.equals(expectedToken)){
			SyntaxNode node = new SyntaxNode(SyntaxNode.TERM_DIVIDE, currentLineNum, currentOffset, currentToken);
			advance();
			return node;
		}
		else if (expectedToken.equals("+") && currentToken.equals(expectedToken)){
			SyntaxNode node = new SyntaxNode(SyntaxNode.MATH_ADD, currentLineNum, currentOffset, currentToken);
			advance();
			return node;
		}
		else if (expectedToken.equals("-") && currentToken.equals(expectedToken)){
			SyntaxNode node = new SyntaxNode(SyntaxNode.MATH_SUBTRACT, currentLineNum, currentOffset, currentToken);
			advance();
			return node;
		}
		else if (expectedToken.equals(",") && currentToken.equals(expectedToken)) {
			advance();
			return null;
		}
		else if (expectedToken.equals("==") && currentToken.equals(expectedToken)) {
			SyntaxNode node = new SyntaxNode(SyntaxNode.COMPARISON, currentLineNum, currentOffset, "==");
			advance();
			return node;
		}
		else if (expectedToken.equals("{") && currentToken.equals(expectedToken)){
			advance();
			return null;
		}
		else if (expectedToken.equals("}") && currentToken.equals(expectedToken)){
			advance();
			return null;
		}
		else if (expectedToken.equals("while") && currentToken.equals(expectedToken)) {
			SyntaxNode node = new SyntaxNode(SyntaxNode.WHILE, currentLineNum, currentOffset, "");
			advance();
			return node;
		}
		else if (expectedToken.equals("if") && currentToken.equals(expectedToken)) {
			SyntaxNode node = new SyntaxNode(SyntaxNode.IF, currentLineNum, currentOffset, "");
			advance();
			return node;
		}
		if (expectedToken.equals("else") && currentToken.equals(expectedToken)){
			advance();
			return null;
		}
		else if (expectedToken.equals(";") && currentToken.equals(expectedToken)) {
			advance();
			return null;
		}
		else if (expectedToken.equals("=") && currentToken.equals(expectedToken)) {
			SyntaxNode node = new SyntaxNode(SyntaxNode.ASSIGN, currentLineNum, currentOffset, "=");
			advance();
			return node;
		
		}
		else if (currentToken.equals(expectedToken)) {
			SyntaxNode node = new SyntaxNode(currentType, currentLineNum, currentOffset, currentToken);
			advance();
			return node;
		}
		//Handles erroneous terminals.
		else {
			if (currentToken.equals(expectedToken)) {
				advance();
    		}
			return null;
		}
	}

	//Accept type function.
	boolean acceptType(int cType, int expectedType) {
		if (cType == expectedType) {
			return true;
		}
		else {
			return false;
		}
	}
	
	//Ensures program does not go out of bounds.
	void boundsCheck (int currentIndex, int tokensLength) {
		if (currentIndex >= 0 && currentIndex < tokens.length){
			updateVals();
		}
		else {
			currentToken = "";
			currentType = LexToken.UNKNOWN;
			currentLineNum = 0;
			currentOffset = 0;
		}
	}

	//Helper function to advance current index and ensure no out of bounds errors.
	void advance() {
		currentIndex +=1;
		boundsCheck(currentIndex, tokens.length);
	}
	
	//Constructor.
	Syntax(LexToken tokens[])
	{
		this.tokens = tokens;

		if (currentIndex < tokens.length) {
			updateVals();
		}
		else {
			currentToken = "";
			currentType = LexToken.UNKNOWN;
		}
	}
	
	SyntaxNode parse()
	{
		return parseProgram();
	}
	
	//Returns errors.
	SyntaxError[] getErrors() {
		return errors.toArray(new SyntaxError[0]);
	}

	//Adds errors to error list.
	void syntaxError(String message) {
		errors.add(new SyntaxError(currentType, currentLineNum, currentOffset, message));

		while (currentToken.equals(")") == false && currentToken.equals("}") == false && currentToken.equals(";") == false && 
           currentIndex < tokens.length) {
			advance();
		}

	}
}