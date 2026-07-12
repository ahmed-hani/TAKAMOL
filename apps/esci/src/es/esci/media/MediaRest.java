package es.esci.media;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.Hashtable;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;

/**
 * This class use Jax-RS API to allow esci encoded media access.<br/>
 * To call a method of this class, use "/rest/media/{methodPath}" after server url.
 * 
 */

@Path("/media")
public class MediaRest {

    @SuppressWarnings("serial")
    private static final Map<String, String> extMap = new Hashtable<String, String>() {
                                                        {
                                                            put("mp3", "audio/mp3");
                                                            put("ogg", "audio/ogg");
                                                            put("wav", "audio/wav");
                                                            put("webm",
                                                                "video/webm; codecs=\"vp8, vorbis\"");
                                                            put("mp4",
                                                                "video/mp4; codecs=\"avc1.42E01E, mp4a.40.2\"");
                                                            put("ogv",
                                                                "video/ogg; codecs=\"theora, vorbis\"");
                                                        }
                                                    };

    /**
     * Access to an esci encoded media by RecordKey and file extension.
     * URL: eversuiteServ/rest/media/{RecordKey}.{ext}
     */
    @GET
    @Path("{RecordKey}.{MediaExt}")
    @Produces("*/*")
    public Response getMedia(
                             @PathParam("RecordKey") int RecordKey,
                             @Context HttpHeaders hh,
                             @PathParam("MediaExt") String mediaExt) throws IOException {

        mediaExt = mediaExt.toLowerCase();
        // getFile
        File resultFile = Media.getMedia(RecordKey).getEncodedMedia(mediaExt);
        if (resultFile.exists()) {
            // build tag
            EntityTag tag = new EntityTag(new String(
                    resultFile.length() + "-" + resultFile.lastModified()), true);
            // get header of HTTP request
            MultivaluedMap<String, String> headerParams = hh.getRequestHeaders();

            // file already in browser cache ?
            if (headerParams.containsKey("If-Match") && headerParams.get("If-Match").equals(tag) || headerParams.containsKey("If-Modified-Since") && headerParams.get("If-Modified-Since").equals(new Date(
                    resultFile.lastModified()))) {
                return Response.notModified().build();
            }
            else {
                // Request ask a part of the file only ?
                if (((headerParams.containsKey("If-Range") && headerParams.get("If-Range").equals(tag)) || !headerParams.containsKey("If-Range")) && headerParams.containsKey("Range")) {

                    String range = headerParams.get("Range").get(0);
                    Pattern p = Pattern.compile("^bytes=(\\d*)-\\d*$");
                    Matcher m = p.matcher(range);
                    m.matches();
                    long begining;

                    if (m.group(1).length() == 0)
                        begining = 0;
                    else
                        begining = Integer.parseInt(m.group(1));
                    ResponseBuilder rb;
                    if (begining == 0) {
                        rb = Response.ok(resultFile);
                    }
                    else {
                        InputStream is = new FileInputStream(resultFile);
                        is.skip(begining);
                        rb = Response.ok(is);
                    }

                    rb.tag(tag);
                    rb.header("Accept-Ranges", "bytes");
                    rb.type(extMap.get(mediaExt));
                    rb.lastModified(new Date(resultFile.lastModified()));
                    rb.header("Content-Range",
                              "bytes " + begining + "-" + (resultFile.length() - 1) + "/" + resultFile.length());
                    rb.status(206);
                    return rb.build();
                }

                // standard response
                else {
                    ResponseBuilder rb;
                    rb = Response.ok(resultFile);
                    rb.tag(tag);
                    rb.header("Accept-Ranges", "bytes");
                    rb.type(extMap.get(mediaExt));
                    rb.lastModified(new Date(resultFile.lastModified()));
                    return rb.build();
                }
            }
        }
        else
            return Response.status(404).build();
    }
}