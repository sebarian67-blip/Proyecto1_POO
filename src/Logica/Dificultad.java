package Logica;

public enum Dificultad {
	FACIL,
	MEDIO,
	DIFICIL,
	EXPERTO,
	LEGENDARIO;
	
	public String toString() {
		switch (this) {
			case FACIL:
				return "Fácil"; 
			case MEDIO:
				return "Medio";
			case DIFICIL:
				return "Difícil"; 
			case EXPERTO:
				return "Experto";
			case LEGENDARIO:
				return "Legendario";
			default:
				return "Dificultad no Designada";
		}
	}
}