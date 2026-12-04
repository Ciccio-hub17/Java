package hydraulic;

/**
 * Represents a split element, a.k.a. T element
 * 
 * During the simulation each downstream element will
 * receive a stream that is half the input stream of the split.
 */

public class Split extends Element {

	/**
	 * Constructor
	 * @param name name of the split element
	 */
	public Split(String name) {
		this(name, 2);
	}

	protected Split(String name, int numOutputs) {
		super(name, numOutputs);
	}

	@Override 
	public void connect(Element elem, int index){
		connectOutput(elem, index);
	}

	@Override 
	public Element[] getOutputs (){
		Element[] outputs = new Element[getOutputCount()];
		for (int i = 0; i < outputs.length; i++) {
			outputs[i] = getOutputAt(i);
		}
		return outputs;
	}

	@Override
	void simulate(double inputFlow, SimulationObserver observer, boolean enableMaxFlowCheck) {
		double outputFlow = inputFlow / 2.0;
		notifyFlow(observer, inputFlow, enableMaxFlowCheck, outputFlow, outputFlow);
		for (int i = 0; i < getOutputCount(); i++) {
			Element output = getOutputAt(i);
			if (output != null) {
				output.simulate(outputFlow, observer, enableMaxFlowCheck);
			}
		}
	}

	@Override
	public boolean delete() {
		return !hasMultipleConnectedOutputs() && super.delete();
	}
	
}
