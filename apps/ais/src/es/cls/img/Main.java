package es.cls.img;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.GnuParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.OptionBuilder;
import org.apache.commons.cli.OptionGroup;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import com.google.gson.Gson;

import es.cls.img.tools.file.FileTool;
import es.cls.img.rendered.RenderedDocument;
import es.cls.img.rendering.Engine;

public class Main {

    @SuppressWarnings("static-access")
    public static Options constructOptions() {
        final Options options = new Options();
        OptionGroup og = new OptionGroup();
        og.addOption(OptionBuilder.withArgName("file").hasArg().withLongOpt("add_document").withDescription("document file to be added").create("a"));
        og.addOption(new Option("d", "delete_document", false, "delete document's rendered views"));
        og.addOption(new Option(
                "i",
                "infos",
                false,
                "get document's informations on rendered views"));
        og.addOption(OptionBuilder.withArgName("page_number").hasArg().withLongOpt("get_page").withDescription("number of page to get as jpeg (generated file name written to stdout)").create("p"));
        og.addOption(OptionBuilder.withLongOpt("get_thumb").withDescription("to get thumbnail of document as png (generated filename written to stdout)").create("t"));

        og.addOption(new Option("h", "help", false, "print help (this screen)"));

        options.addOption(OptionBuilder.withArgName("path").hasArg().withDescription("working directory").withLongOpt("working_directory").create("w")).addOption(OptionBuilder.withArgName("ref").hasArgs().withDescription("document reference").withLongOpt("reference").create("r")).addOptionGroup(og).addOption(OptionBuilder.withArgName("output_file").hasArg().withLongOpt("output_file").withDescription("result file (for options -i,-p and -t)").create("o"));

        return options;
    }

    public static void main(String[] args) throws Exception {
        final CommandLineParser cmdLineParser = new GnuParser();
        boolean print_help = false;
        OutputStream out = null;

        final Options Options = constructOptions();
        CommandLine commandLine = null;
        try {
            commandLine = cmdLineParser.parse(Options, args);
            String path = null;
            String ref = null;

            if (commandLine.hasOption("h")) {
                print_help = true;
            }
            else if (!commandLine.hasOption("r")) {
                print_help = true;
            }
            else {
                path = commandLine.getOptionValue("w");
                ref = commandLine.getOptionValue("r");
                String o = commandLine.getOptionValue("o");
                Engine engine = new Engine(path);
                File ftemp = null;

                if (o != null) {
                    out = new FileOutputStream(o);
                }

                if (commandLine.hasOption("a")) {
                    File file = new File(commandLine.getOptionValue("a"));

                    RenderedDocument renderedDocument = engine.addDocument(ref, file);
                    Gson gson = new Gson();
                    String json = gson.toJson(renderedDocument);
                    System.out.println(json);
                }
                else if (commandLine.hasOption("d")) {
                    boolean ret = engine.deleteDocument(ref);
                    Gson gson = new Gson();
                    String json = gson.toJson(ret);
                    System.out.println(json);
                }
                else if (commandLine.hasOption("p")) {
                    int page = Integer.parseInt(commandLine.getOptionValue("p"));
                    if (out == null) {
                        ftemp = File.createTempFile(ref + "-" + page + "_", ".jpg");
                        out = new FileOutputStream(ftemp);
                    }
                    engine.getPage(ref, page, out);
                    System.out.println(ftemp.getCanonicalPath());

                }
                else if (commandLine.hasOption("t")) {
                    if (out == null) {
                        ftemp = File.createTempFile(ref + "-thumb_", ".jpg");
                        out = new FileOutputStream(ftemp);
                    }
                    engine.getThumbnail(ref, 0, out);
                    System.out.println(ftemp.getCanonicalPath());
                }
                else if (commandLine.hasOption("i")) {
                    String json = engine.getDocumentJSON(ref);
                    try (ByteArrayInputStream bai = new ByteArrayInputStream(json.getBytes());
                            BufferedInputStream bin = new BufferedInputStream(bai)) {
                        FileTool.copyStream(bin, System.out);
                    }

                }
            }
        }
        catch (ParseException parseException) // checked exception
        {
            System.err.println("Encountered exception while parsing arguments :\n" + parseException.getMessage());
            print_help = true;
        }
        finally {
        }

        if (print_help) {
            HelpFormatter formatter = new HelpFormatter();
            formatter.printHelp("Main [-w <path>] -r <ref> [-a <file>|-d |-p <page_number>| -t| -i| -o <output_file>]", "Rendering utility", constructOptions(), "\r\n" + "examples : \r\n" + "- add a document                   : run -r 12 -a c:\\document.docx \r\n" + "- get document thumbnail           : run -r 12 -t -o c:\\thumb.png\r\n" + "- get 2nd page of document         : run -r 12 -p 2 -o c:\\page_2.jpg\r\n" + "- get document informations        : run -r 12 -i\r\n" + "- delete document's rendered views : run -r 12 -d\r\n");
        }

    }
}
