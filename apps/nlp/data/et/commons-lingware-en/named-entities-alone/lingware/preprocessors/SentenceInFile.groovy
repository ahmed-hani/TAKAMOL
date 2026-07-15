import com.lingway.xtirp.Layer

// A preprocessor which creates a root layer containing a single sentence
{stream, registry ->
	def root = new Layer(stream.text)
	root.createVirtualChild("sentence")
	return root
}