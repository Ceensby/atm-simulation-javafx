package tr.edu.topkapi.command;

public interface Command {
	void execute();
	void undo();
}
