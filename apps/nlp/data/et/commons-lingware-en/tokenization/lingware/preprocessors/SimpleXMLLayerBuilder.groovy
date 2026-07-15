import com.lingway.xtirp.Layer
import javax.xml.parsers.SAXParserFactory
import org.xml.sax.helpers.DefaultHandler
import org.xml.sax.*

class SimpleXMLLayerHandler extends DefaultHandler {
	def layers = []
	def root;
	def registry;
	def end;
	def miscLayerStack = new Stack();
	def catProperty;
	def lemmaProperty;
	StringBuilder text = new StringBuilder()
	StringBuilder localtext = new StringBuilder();

	public void startDocument() {
		root = new Layer("")
		root.start = text.length()
		layers << root
	}

	void startElement(String ns, String localName, String qName, Attributes atts) {
		def miscLayer = new Layer("")
		miscLayer.name = qName
		miscLayer.start = text.length()
		miscLayerStack.add(miscLayer)
		def attrCount = atts.getLength();
		for (int i = 0; i < attrCount; i++) {
			def attName = atts.getQName(i);
			def attValue = atts.getValue(i);
			miscLayer.properties.put(attName, attValue)
		}
	}

	void characters(char[] chars, int offset, int length) {
		text.append(chars, offset, length)
	}

	void endElement(String ns, String localName, String qName) {
		def miscLayer = miscLayerStack.pop()
		miscLayer.attach(root)
		layers << miscLayer
		if (miscLayer) {
			miscLayer.end = text.length()
		}
	}

	public void endDocument() {
		root.end = text.length()
	}
}



{stream, registry ->

	def handler = new SimpleXMLLayerHandler(registry: registry)
	def reader = SAXParserFactory.newInstance().newSAXParser().getXMLReader()
	reader.setContentHandler(handler)
	reader.parse(new InputSource(stream))
	String text = handler.text.toString()
	handler.layers.each {
		it.rawtext = text
	}
	return handler.root

}
