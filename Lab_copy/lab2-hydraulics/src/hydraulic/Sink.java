package hydraulic;

/**
 * Represents the sink, i.e. the terminal element of a system
 *
 */
public class Sink extends Element {
	/**
	 * Constructor
	 * @param name name of the sink element
	 */
	public Sink(String name) {
		super(name, 1);
	}

	@Override 
	public void connect(Element elem) {	}

	@Override
	public Element getOutput (){
		return null;
	}

	@Override
	void simulate(double inputFlow, SimulationObserver observer, boolean enableMaxFlowCheck) {
		notifyFlow(observer, inputFlow, enableMaxFlowCheck, SimulationObserver.NO_FLOW);
	}
}
