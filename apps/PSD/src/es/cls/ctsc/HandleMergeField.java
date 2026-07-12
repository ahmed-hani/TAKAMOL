package es.cls.ctsc;

import com.aspose.words.DocumentBuilder;
import com.aspose.words.FieldMergingArgs;
import com.aspose.words.IFieldMergingCallback;
import com.aspose.words.ImageFieldMergingArgs;

public class HandleMergeField implements IFieldMergingCallback {

	/**
	 * This handler is called for every mail merge field found in the document,
	 * for every record found in the data source.
	 */
	public void fieldMerging(FieldMergingArgs e) throws Exception {
		if (mBuilder == null)
			mBuilder = new DocumentBuilder(e.getDocument());

		DocumentBuilder builder = new DocumentBuilder(e.getDocument());
		if (e.getFieldName().equals("Description")) {
			// Create document builder
			// Move cursor to field
			builder.moveToField(e.getField(), true);
			// Insert HTML
			String htmlStr = "<body dir='rtl'>" + e.getFieldValue().toString() + "</body>";
			builder.insertHtml(htmlStr);
			// Remove the string representation of HTML
			e.setText("");
		}
	}

	public void imageFieldMerging(ImageFieldMergingArgs args) throws Exception {
		// Do nothing.
	}

	private DocumentBuilder mBuilder;

}
