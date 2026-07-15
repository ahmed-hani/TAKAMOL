/**
 * This script works only with phantomjs
 */
var port, server, service,
    system = require('system');

if (system.args.length !== 2) {
    console.log('Usage: serverkeepalive.js <portnumber>');
    phantom.exit(1);
} else {
    port = system.args[1];
    server = require('webserver').create();

    service = server.listen(port, { keepAlive: true }, function (request, response) {

    	var url = null;
        var reqUrl = request.url;
        var p = reqUrl.indexOf("?");
        if (p > -1) {
            var query = reqUrl.substr(p + 1);
            var params = {};
            var parts = query.split("&");
            for (var i = 0; i < parts.length; i++) {
                var part = parts[i];
                p = part.indexOf("=");
                if (p > -1) {
                    var name = part.substr(0, p);
                    var value = part.substr(p + 1);
                    params[name] = value;
                }
            }
            url = params["url"];
            if (url) {
                processPage(params);
                console.log("done for : " + url);
            }
        }

        console.log('Request at ' + new Date());

        var body = JSON.stringify(request, null, 4);
        response.statusCode = 200;
        response.headers = {
            'Cache': 'no-cache',
            'Content-Type': 'text/plain',
            'Connection': 'Keep-Alive',
            'Keep-Alive': 'timeout=5, max=100',
            'Content-Length': body.length
        };
        response.write(body);
        response.close();
    });

    if (service) {
        console.log('Web server running on port ' + port);
    } else {
        console.log('Error: Could not create web server listening on port ' + port);
        phantom.exit();
    }
}

function processPage(params) {
    var url = params["url"];
    var rootPath = params["path"] || ".";
    var width = params["width"] || 1000;
    var height = params["height"] || 800;

    var p = url.lastIndexOf("/");
    var fileName = url.substr(p + 1) + ".jpg";
    var page = new WebPage();
    page.viewportSize = { width: 400, height: 400 };
    page.open(url, function (status) {
        page.clipRect = {top: 0, left: 0, width: width, height: height};
        var fullPath = rootPath + "/" + fileName;
        page.render(fullPath);
    });    
}