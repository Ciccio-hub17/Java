package hydraulic;


/**
 * Represents the generic abstract element of an hydraulics system.
 * It is the base class for all elements.
 *
 * Any element can be connect to a downstream element
 * using the method {@link #connect(Element) connect()}.
 * 
 * The class is abstract since it is not intended to be instantiated,
 * though all methods are defined to make subclass implementation easier.
 */
public abstract class Element {
	private final String name;
	private Element input;
	private final Element[] outputs;
	private double maxFlow = Double.POSITIVE_INFINITY;

	protected Element(String name, int numOutputs) {
		this.name = name;
		this.outputs = new Element[numOutputs];
	}
	/**
	 * getter method for the name of the element
	 * 
	 * @return the name of the element
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * Connects this element to a given element.
	 * The given element will be connected downstream of this element
	 * 
	 * In case of element with multiple outputs this method operates on the first one,
	 * it is equivalent to calling {@code connect(elem,0)}. 
	 * 
	 * @param elem the element that will be placed downstream
	 */
	public void connect(Element elem) {
		connectOutput(elem, 0);
	}
	
	/**
	 * Connects a specific output of this element to a given element.
	 * The given element will be connected downstream of this element
	 * 
	 * @param elem the element that will be placed downstream
	 * @param index the output index that will be used for the connection
	 */
	public void connect(Element elem, int index){
		if (index == 0) {
			connect(elem);
		}
	}
	
	/**
	 * Retrieves the single element connected downstream of this element
	 * 
	 * @return downstream element
	 */
	public Element getOutput(){
		return outputs[0];
	}

	/**
	 * Retrieves the elements connected downstream of this element
	 * 
	 * @return downstream element
	 */
	public Element[] getOutputs(){
		return null;
	}

	protected final Element getOutputAt(int index) {
		return outputs[index];
	}

	protected final int getOutputCount() {
		return outputs.length;
	}

	protected final void connectOutput(Element elem, int index) {
		Element previous = outputs[index];
		if (previous != null && previous.input == this) {
			previous.input = null;
		}
		outputs[index] = elem;
		if (elem != null) {
			elem.input = this;
		}
	}

	protected final boolean hasMultipleConnectedOutputs() {
		int connected = 0;
		for (Element output : outputs) {
			if (output != null && ++connected > 1) {
				return true;
			}
		}
		return false;
	}

	private void replaceOutput(Element previous, Element replacement) {
		for (int i = 0; i < outputs.length; i++) {
			if (outputs[i] == previous) {
				connectOutput(replacement, i);
				return;
			}
		}
	}

	void startSimulation(SimulationObserver observer, boolean enableMaxFlowCheck) {
	}

	abstract void simulate(double inputFlow, SimulationObserver observer, boolean enableMaxFlowCheck);

	protected final void notifyFlow(SimulationObserver observer, double inputFlow, boolean enableMaxFlowCheck,
			double... outputFlows) {
		observer.notifyFlow(getClass().getSimpleName(), name, inputFlow, outputFlows);
		if (enableMaxFlowCheck && !Double.isNaN(inputFlow) && inputFlow > maxFlow) {
			observer.notifyFlowError(getClass().getSimpleName(), name, inputFlow, maxFlow);
		}
	}

	public boolean delete() {
		Element downstream = null;
		for (Element output : outputs) {
			if (output != null) {
				downstream = output;
				break;
			}
		}

		if (input != null) {
			input.replaceOutput(this, downstream);
		} else if (downstream != null && downstream.input == this) {
			downstream.input = null;
		}

		input = null;
		for (int i = 0; i < outputs.length; i++) {
			outputs[i] = null;
		}
		return true;
	}
	
	/**
	 * Defines the maximum input flow acceptable for this element
	 * 
	 * @param maxFlow maximum allowed input flow
	 */
	public void setMaxFlow(double maxFlow) {
		this.maxFlow = maxFlow;
	}

	@Override
	public String toString(){
		StringBuilder buffer = new StringBuilder("[%s]".formatted(getName()));
		int n = buffer.length();
		Element[] out = getOutputs();
		
		if( out!=null ){
			final String OUTPUT  =" +-> ";
			final String FILL    ="\n |   ";
			final String LASTFILL="\n     ";
			final String LASTOUT =out.length==1?" --> ":" \\-> ";
		
			for(int i=0; i<out.length; ++i) {
				if(i>0) buffer.append("\n");
				String outString = out[i] == null?" * ":out[i].toString();
				if(i==out.length-1) buffer.append(LASTOUT).append(outString.replace("\n",LASTFILL));
				else buffer.append(OUTPUT).append(outString.replace("\n",FILL));
			}
		}
		String res = buffer.toString().replace("\n", ("\n%"+n+"s").formatted(""));
		return res;
	}
}
