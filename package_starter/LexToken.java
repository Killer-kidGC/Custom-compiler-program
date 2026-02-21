public class LexToken {
	public static final int IDENTIFIER = 1;
	public static final int TYPE_NAME = 2;
	public static final int LITERAL_NUMBER = 3;
	public static final int LITERAL_STRING = 4;
	public static final int SYNTAX_TOKEN = 5;
	public static final int KEYWORD = 6;
	public static final int UNKNOWN = 7;
	public int type;
	public int lineNumber;
	public int characterOffset;
	public String token;

	public LexToken()
		{
		
		}

	public LexToken(int type, int lineNumber, int characterOffset, String token)
		{
		this.type = type;
		this.lineNumber = lineNumber;
		this.characterOffset = characterOffset;
		this.token = token;
		//System.out.println(type + " ln " + lineNumber + " co " + characterOffset + " tkn " + token); 
		}

	public String toString() {
		if (type == IDENTIFIER){
			return "IDENTIFIER [" + token + "]";
		}
		else if (type == TYPE_NAME){
			return "TYPE_NAME [" + token + "]";
		}
		else if (type == LITERAL_NUMBER){
			return "LITERAL NUMBER [" + token +  "]";
		}
		else if (type == LITERAL_STRING) {
			return "LITERAL STRING [" + token + "]";
		}
		else if (type == SYNTAX_TOKEN) {
			return "SYNTAX TOKEN [" + token + "]";
		}
		else if (type == KEYWORD) {
			return "KEY WORD [" + token + "]";
		}
		else{
			return "UNKNOWN";
		}
	}
}