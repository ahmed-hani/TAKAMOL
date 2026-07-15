package es.cls.img;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

import es.cls.img.rendered.RenderedPage;
import es.cls.img.rendered.RenderedDocument;
import es.cls.img.rendering.Engine;

public class Example {


    public static void main(String[] args) throws Exception {
        //first instanciate Engine
        Engine engine = new Engine();

        ///   adding a DOCX file with an Unique ref (prefer numeric-only reference)
        engine.addDocument("12345", new File("/mes fichier/monDoc.docx"));

        ///   getting thumbnail ( only ref is needed )
        try (OutputStream fout = new FileOutputStream("thumb.png")) {
            engine.getThumbnail("12345", 0, fout);
        }

        ///   getting image of page 2
        try (OutputStream fout = new FileOutputStream("page_2.jpg")) {
            engine.getPage("12345", 2, fout);
        }

        ///   getting information on rendered view of nomDoc.docx
        RenderedDocument rdoc = engine.getDocument("12345");
        /* JSONified RenderedDoc looks like below :
        {
            "ref"  : "12345",
            "label": "monDoc.docx",
            "pages": [{
                        "number":1,
                        "title":"page : 1",
                        "mimeType":"image/jpeg",
                        "width":2121,
                        "height":3000,
                      },{
                         "number":2,
                         "title":"page : 2",
                         "mimeType":"image/jpeg",
                         "width":2121,
                         "height":3000,
                      }]
         }   
         */      

        //getting a page image  using RenderedDocument
        try (OutputStream fout = new FileOutputStream("page_1.jpg")) {
            RenderedPage firstPage = rdoc.getPage(1);
            engine.getPage(rdoc, firstPage, fout);
        }

    }

}
