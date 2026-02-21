import java.util.Stack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Lex {

	char[] srcArray;
	ArrayList<LexToken> tokenArray = new ArrayList<>();
	
	//Lexical rules:
	String[] keyWords = {"if", "else", "while", "return"};
	String[] syntaxTokens = {"=", "*", "/", "+", "-", "(", ")", "[", "]", "{", "}", ";", ","};
	String[] typeNames = {"int", "float", "string", "bool"};
	char[] whiteSpaceChars = {' ', '\t', '\n', '\r'};
	List<LexError> lexErrors = new ArrayList<>();


	Lex(String input)
		{
			//Convert to character array.
			srcArray = input.toCharArray();
		}
	
	LexToken[] getTokens()
		{
			int strLength = srcArray.length;
			Stack<Character> charStack = new Stack<>();
			int lineNum = 1;
			int chrOffset = 0;

			//Iterate through the whole string.
			for (int i = 0; i < strLength; i++) {
				//STRING PARSING MODE:
				if (srcArray[i] == '"') {
					i += 1;
					while (srcArray[i] != '"') {
						charStack.push(srcArray[i]);

						if (i == strLength-1) {
							lexErrors.add(new LexError(LexError.UNKNOWN_STRING_FORMAT, lineNum, chrOffset, "Invalid String At " + chrOffset + " On Line: " + lineNum));
							break;
						}
						else {
							i += 1;
						}
					}
					StringBuilder buffS = new StringBuilder();
					for (Character c : charStack){
						buffS.append(c);
					}
					String string = buffS.toString();
					tokenArray.add(new LexToken(4, lineNum, chrOffset, string));
					charStack.clear();
					continue;
				}

				//STANDARD PARSING MODE:

				//Syntax token checker.
				String chStr = Character.toString(srcArray[i]);
				String word = "";

				if (Arrays.asList(syntaxTokens).contains(chStr)) {
					if (!charStack.isEmpty()) {
						StringBuilder buf = new StringBuilder();

						//Turns the word from the stack into a string.
						for (Character c : charStack) {
							buf.append(c);
							word = buf.toString();
						}

						//Check if any of the variables are 'true', if so then tokenise.
						//Check for key words.
						if (Arrays.asList(keyWords).contains(word)){
							tokenArray.add(new LexToken(LexToken.KEYWORD, lineNum, chrOffset, word));
						} 
						//Check for type names.
						else if (Arrays.asList(typeNames).contains(word)){
							tokenArray.add(new LexToken(LexToken.TYPE_NAME, lineNum, chrOffset, word));
						} 
						//Check for numbers.
						else if (isInt(word) == true){
							tokenArray.add(new LexToken(LexToken.LITERAL_NUMBER, lineNum, chrOffset, word));
						}
						//Check for identifiers.
						else if (isInt(word) == false && isInt(Character.toString(word.charAt(0))) == false) {
							tokenArray.add(new LexToken(LexToken.IDENTIFIER, lineNum, chrOffset, word));
						} 
						//Erroneous input.
						else{
							tokenArray.add(new LexToken(LexToken.UNKNOWN, lineNum, chrOffset, word));
							
							if (isInt(Character.toString(word.charAt(0)))) {
								lexErrors.add(new LexError(LexError.UNKNOWN_NUMBER_FORMAT, lineNum, chrOffset, "Invalid Number At " + chrOffset + " On Line: " + lineNum));
							}

						} 
						
						chrOffset += word.length();
						charStack.clear();
					}
					//Handle "==".
					if (srcArray[i] == '=' && i + 1 < srcArray.length && srcArray[i + 1] == '='){
						tokenArray.add(new LexToken(5, lineNum, chrOffset, "=="));
						i++;
					}
					else{
						tokenArray.add(new LexToken(5, lineNum, chrOffset, chStr));
					}

					chrOffset += 1;
				}
				//White space checker.
				else{
					boolean inWhiteSpace = new String(whiteSpaceChars).indexOf(srcArray[i]) >= 0;

					//When whitespace is hit then take characters from stack and tokenise.
					if (i < (strLength) && inWhiteSpace == true) {
						StringBuilder buf = new StringBuilder();
						
						//Turns the word from the stack into a string.
						for (Character c : charStack){
							buf.append(c);
							word = buf.toString();
						}

						//Handles new lines.
							if(srcArray[i] == '\n') {
								lineNum += 1;
								chrOffset = 0;
							}
						
							//Check if any of the variables are 'true', if so then tokenise.
							if (word.isEmpty()){
								charStack.clear();
								continue;
							}
							//Check for key words.
							if (Arrays.asList(keyWords).contains(word)){
								tokenArray.add(new LexToken(LexToken.KEYWORD, lineNum, chrOffset, word));
							} 
							//Check for type names.
							else if (Arrays.asList(typeNames).contains(word)){
								tokenArray.add(new LexToken(LexToken.TYPE_NAME, lineNum, chrOffset, word));
							} 
							//Check for numbers.
							else if (isInt(word) == true){
								tokenArray.add(new LexToken(LexToken.LITERAL_NUMBER, lineNum, chrOffset, word));
							}
							//Check for identifiers.
							else if (isInt(word) == false && isInt(Character.toString(word.charAt(0))) ==  false) {
								tokenArray.add(new LexToken(LexToken.IDENTIFIER, lineNum, chrOffset, word));
							} 
							//Erroneous input.
							else{
								tokenArray.add(new LexToken(LexToken.UNKNOWN, lineNum, chrOffset, word));
								if (isInt(Character.toString(word.charAt(0)))) {
									lexErrors.add(new LexError(LexError.UNKNOWN_NUMBER_FORMAT, lineNum, chrOffset, "Invalid Number At " + chrOffset + " On Line: " + lineNum));
								}
								else {
									lexErrors.add(new LexError(LexError.OTHER, lineNum, chrOffset, "Other Error At " + chrOffset + " On Line: " + lineNum));
								}
							
							} 
							
							chrOffset += word.length();
							charStack.clear();	
					}
					//When whitespace is hit and array has been fully read, end function.
					else if (i == strLength && inWhiteSpace == true){
						return tokenArray.toArray(new LexToken[0]);

					}

					//Ensures no white space characters are added (ignores them).
					if (!inWhiteSpace) {
						charStack.push(srcArray[i]);
					}
					chrOffset += 1;						
				}
			}

		return tokenArray.toArray(new LexToken[0]);
	}
	
	//Returns error array.
	LexError[] getErrors() {
		return lexErrors.toArray(new LexError[0]);
	}
	
	//Checks if the token is an integer.
	Boolean isInt(String word) {
		if (word.isEmpty() == false){
			for (int i = 0; i < word.length(); i++){
				//Checks if each character is a digit.
				if(Character.isDigit(word.charAt(i)) == false){
					return false;
				}
				continue;
			}
			return true;
		}
		return false;
	}
}
