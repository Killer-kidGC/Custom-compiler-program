import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

//Scope class for tree to track scope.
class ScopeNode {
	int nodeID;
	ScopeNode parentNode;
	List<ScopeNode> childrenNodes = new ArrayList<>();
	//Constructor.
	ScopeNode(int id, ScopeNode parent) {
		this.nodeID = id;
		this.parentNode = parent;
	} 
}

public class Semantic {

	SyntaxNode semanticTree;
	Map<String, ScopeNode> scopeMap = new HashMap<>();
	Map<String, String> variableValue = new HashMap<>();
	Map<String, Integer> variableType = new HashMap<>();
	Map<Integer, String> errorNames = new HashMap<>();
	ScopeNode root = new ScopeNode(0, null);
	ScopeNode currentScope = root;
	int nodeID = 0;
	List<SemanticError> errors = new ArrayList<>();
	//Used to notify valid input.
	final int VALID = 30;
	
	//Sets scope for variable.
	int declareVariableScope(SyntaxNode node, ScopeNode currentScope) {
		String variableName = node.children[1].token; 
		//Checks if variable is already declared in the current scope.
		if (scopeMap.containsKey(variableName) && scopeMap.get(variableName) == currentScope) {
			return SemanticError.REDECLARED_VARIABLE;
		}
		//If not declared, scope is assigned to a variable key in a map.
		else {
			scopeMap.put(variableName, currentScope);
			return VALID;
		}
	}

	//Checks that the given node is valid in the use of the scope of current variable.
	int checkScope(SyntaxNode syntaxNode) {
		//Starting position in tree is the current scope.
		ScopeNode currentTreeScope = currentScope;
		ScopeNode node = scopeMap.get(syntaxNode.token);

		//Loops through tree.
		while (currentTreeScope != null && node != null) {
			//Compare nodes.
			if (currentTreeScope.nodeID == node.nodeID) {
				return VALID; 
			}
			else {
				//Incrememts back up tree.
				currentTreeScope = currentTreeScope.parentNode;
			}
		}
		//Otherwhise variable does not exist in scope.
		return SemanticError.UNDECLARED_VARIABLE;
	}

	//Checks that variables can be assigned a particular value.
	int assignVariableCheck(SyntaxNode node, SyntaxNode node2) {
		//If valid, variable is assigned its valye in a map.
		if (node != null && node2 != null && node.type == SyntaxNode.IDENTIFIER && checkScope(node) == VALID) {
			if (node2.type == SyntaxNode.IDENTIFIER && variableType.get(node.token).equals(variableType.get(node2.token)) && checkScope(node2) == VALID) {
				variableValue.put(node.token, node2.token);
				return VALID;
			}
			else if (variableType.get(node.token).equals(node2.type)) {
				variableValue.put(node.token, node2.token);
				return VALID;
			}
			//Otherwhise it is an invalud assignment.
			else {
				return SemanticError.TYPE_MISMATCH;
			}
		}
		//Or variable does not exist.
		else {
			return SemanticError.UNDECLARED_VARIABLE;
		}
	}

	//Checks operators in maths equations are valid.
	int checkOperators(SyntaxNode node, SyntaxNode operator, SyntaxNode node2) {
		//Check nodes exist and operator is of a valid type.
		if (node != null && operator != null && node2 != null && variableType.get(node.token) != null && variableType.get(node2.token) != null 
			&& (operator.type == SyntaxNode.MATH_ADD || operator.type == SyntaxNode.MATH_SUBTRACT || operator.type == SyntaxNode.TERM_DIVIDE || operator.type == SyntaxNode.TERM_MULTIPLY)) {
			//Check types are equal for two variables.
			if (node.type == SyntaxNode.IDENTIFIER && node2.type == SyntaxNode.IDENTIFIER && variableType.get(node.token).equals(variableType.get(node2.token))) {
				//Check for zero error.
				if (node2.token.equals("0") && operator.type == SyntaxNode.TERM_DIVIDE) {
					return SemanticError.OTHER;
				}
				else {
					return VALID;
				}
			}
			//Check types are equal for variable and a value.
			else if (node.type == SyntaxNode.IDENTIFIER && variableType.get(node.token).equals(variableType.get(node2.token))) {
				//Check for zero error.
				if (node2.token.equals("0") && operator.type == SyntaxNode.TERM_DIVIDE) {
					return SemanticError.OTHER;
				}
				else {
					return VALID;
				}
			}
			//Check types are equal for two values.
			else if (variableType.get(node.token).equals(variableType.get(node2.token))) {
				//Check for zero error.
				if (node2.token.equals("0") && operator.type == SyntaxNode.TERM_DIVIDE) {
					return SemanticError.OTHER;
				}
				else {
					return VALID;
				}
			}
		}
		return SemanticError.OTHER;
	}

	//Check for nested math operations.
	int checkMathValid(SyntaxNode mathNode) {
		//Check mathNode has a value.
		if (mathNode == null) {
			return SemanticError.OTHER;
		}
		//Check mathNode is of a valid type.
		else if (mathNode.type == SyntaxNode.NUMBER || mathNode.type == SyntaxNode.IDENTIFIER) {
			return VALID;
		}
		//Check if mathNode has children and if so if it has atleast two (minimum for an equation).
		if (mathNode.children == null || mathNode.children.length < 2) {
			return SemanticError.OTHER;
		}

		//Assign variables to each child node.
		SyntaxNode node1 = mathNode.children[0];
		SyntaxNode node2 = mathNode.children[1];

		//Check each child has a value.
		if (node1 == null || node2 == null) {
			return SemanticError.OTHER;
		}

		//Recursively set their validity status.
		int node1Status = checkMathValid(node1);
		int node2Status = checkMathValid(node2);

		//Check validity status.
		if (node1Status != VALID) {
			return node1Status;
		}
		else if (node2Status != VALID) {
			return node2Status;
		}
		//Check operator.
		else {
			return checkOperators(node1, mathNode, node2);
		}
	}

	
	//Iterate through the syntax tree.
	void traverseTree(SyntaxNode node) {
		nodeID +=1;
		ScopeNode prevScope = currentScope;

		//Sets current scope.
		if (node.type == SyntaxNode.SCOPE || node.type == SyntaxNode.IF || node.type == SyntaxNode.WHILE) {
			currentScope = new ScopeNode(nodeID, prevScope);
		}

		//Declaration check.
		if (node.type == SyntaxNode.DECLARE) {
			//Set a status.
			int declareStatus  = declareVariableScope(node, currentScope);
			//Check if that status is a valid one, if not output corresponding error message.
			if (declareStatus != VALID) {
				errors.add(new SemanticError(node.type, node.lineNumber, node.characterOffset, "Invalid Declaration, Error Type: " + errorNames.get(declareStatus) + " At Position " + node.characterOffset + " On Line: " + node.lineNumber));				
			}
		}

		//Assignment check.
		if (node.type == SyntaxNode.ASSIGN) {
			SyntaxNode firstNode = node.children[0];
			SyntaxNode operatorNode = node.children[1];
			//Maths handler:
			//Check operator has a value and is of a valid type.
			if (operatorNode != null && (operatorNode.type == SyntaxNode.MATH_ADD || operatorNode.type == SyntaxNode.MATH_SUBTRACT || operatorNode.type == SyntaxNode.TERM_DIVIDE || operatorNode.type == SyntaxNode.TERM_MULTIPLY)) {
				//Set status.
				int mathStatus = checkMathValid(operatorNode);
				//Check if that status is a valid one, if not output corresponding error message.
				if (mathStatus != VALID) {
					errors.add(new SemanticError(node.type, node.lineNumber, node.characterOffset, "Invalid Maths Operation, Error Type: " + errorNames.get(mathStatus) + " At Position " + node.characterOffset + " On Line: " + node.lineNumber));
				}

				
			}
			//Regular assignment handler:
			else {
				//Set status.
				int assignStatus = assignVariableCheck(node.children[0], node.children[1]);
				//Check if that status is a valid one, if not output corresponding error message.
				if (assignStatus!= VALID) {
					errors.add(new SemanticError(node.type, node.lineNumber, node.characterOffset, "Invalid Assignment, Error Type: " + errorNames.get(assignStatus) + " At Position " + node.characterOffset + " On Line: " + node.lineNumber));			
				}
			}
			
		}
		//Recursively traverse tree if there is a child node to traverse.
		if (node.children != null ){
			for (SyntaxNode child : node.children) {
				traverseTree(child);
			}
		}

		currentScope = prevScope;
	}

	//Constructor.
	Semantic(SyntaxNode tree){
		semanticTree = tree;

		errorNames.put(1, "UNDECLARED VARIABLE");
		errorNames.put(2, "REDECLARED VARIABLE");
		errorNames.put(3, "TYPE MISMATCH");
		errorNames.put(4, "Other");

		parse();

	}

	
	Boolean parse(){

		traverseTree(semanticTree);

		return false;
	}
	
	//Returns errors.
	SemanticError[] getErrors(){
		return errors.toArray(new SemanticError[0]);
	}
}
