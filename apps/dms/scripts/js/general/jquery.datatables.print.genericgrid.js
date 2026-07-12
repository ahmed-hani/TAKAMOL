//(function (d) { "function" === typeof define && define.amd ? define(["jquery", "datatables.net", "datatables.net-buttons"], function (e) { return d(e, window, document) }) : "object" === typeof exports ? module.exports = function (e, a) { e || (e = window); if (!a || !a.fn.dataTable) a = require("datatables.net")(e, a).$; a.fn.dataTable.Buttons || require("datatables.net-buttons")(e, a); return d(a, e, e.document) } : d(jQuery, window, document) })(function (d, e, a) {
//    var i = d.fn.dataTable, g = a.createElement("a"); i.ext.buttons.print = {
//        className: "buttons-print",
//        text: function (c) { return c.i18n("buttons.print", "Print") }, action: function (c, b, a, f) {
//            c = b.buttons.exportData(f.exportOptions); a = function (c, a) { for (var b = "<tr>", d = 0, e = c.length; d < e; d++) b += "<" + a + ">" + c[d] + "</" + a + ">"; return b + "</tr>" }; b = '<table class="' + b.table().node().className + '">'; f.header && (b += "<thead>" + a(c.header, "th") + "</thead>"); for (var b = b + "<tbody>", j = 0, i = c.body.length; j < i; j++) b += a(c.body[j], "td"); b += "</tbody>"; f.footer && (b += "<tfoot>" + a(c.footer, "th") + "</tfoot>"); var h = e.open("", ""), c = f.title; "function" ===
//            typeof c && (c = c()); -1 !== c.indexOf("*") && (c = c.replace("*", d("title").text())); h.document.close(); var k = "<title>" + c + "</title>"; d("style, link").each(function () { var c = k, b = d(this).clone()[0], a; "link" === b.nodeName.toLowerCase() && (g.href = b.href, a = g.host, -1 === a.indexOf("/") && 0 !== g.pathname.indexOf("/") && (a += "/"), b.href = g.protocol + "//" + a + g.pathname + g.search); k = c + b.outerHTML }); d(h.document.head).html(k); d(h.document.body).html("<h1>" + c + "</h1><div>" + f.message + "</div>" + b); f.customize && f.customize(h); setTimeout(function () {
//                f.autoPrint //&&
//                (h.print(), h.close())
//            }, 250)
//        }, title: "*", message: "", exportOptions: {}, header: !0, footer: !1, autoPrint: !0, customize: null
//    }; return i.Buttons
//});

//(function (d) {
//    "function" === typeof define && define.amd ? define(["jquery", "datatables.net", "datatables.net-buttons"], function (e) {
//        return d(e, window, document)
//    }) : "object" === typeof exports ? module.exports = function (e, a) {
//        e || (e = window);
//        if (!a || !a.fn.dataTable) a = require("datatables.net")(e, a).$;
//        a.fn.dataTable.Buttons || require("datatables.net-buttons")(e, a);
//        return d(a, e, e.document)
//    } : d(jQuery, window, document)
//})(function (d, e, a) {
//    var i = d.fn.dataTable,
//        g = a.createElement("a");
//    i.ext.buttons.print = {
//        className: "buttons-print",
//        text: function (c) {
//            return c.i18n("buttons.print", "Print")
//        },
//        action: function (c, b, a, f) {
//            c = b.buttons.exportData(f.exportOptions);
//            a = function (c, a) {
//                for (var b = "<tr>", d = 0, e = c.length; d < e; d++) b += "<" + a + ">" + c[d] + "</" + a + ">";
//                return b + "</tr>"
//            };
//            b = '<table class="' + b.table().node().className + '">';
//            f.header && (b += "<thead>" + a(c.header, "th") + "</thead>");
//            for (var b = b + "<tbody>", j = 0, i = c.body.length; j < i; j++) b += a(c.body[j], "td");
//            b += "</tbody>";
//            f.footer && (b += "<tfoot>" + a(c.footer, "th") + "</tfoot>");
//          //  var h = e.open("", ""),
//                c = f.title;
//            "function" ===
//            typeof c && (c = c()); -1 !== c.indexOf("*") && (c = c.replace("*", d("title").text()));
//            //h.document.close();
//            var k = "<title>" + c + "</title>";
//            d("style, link").each(function () {
//                var c = k,
//                    b = d(this).clone()[0],
//                    a;
//                "link" === b.nodeName.toLowerCase() && (g.href = b.href, a = g.host, -1 === a.indexOf("/") && 0 !== g.pathname.indexOf("/") && (a += "/"), b.href = g.protocol + "//" + a + g.pathname + g.search);
//                k = c + b.outerHTML
//            });
//           // d(h.document.head).html(k);
//          //  d(h.document.body).html("<h1>" + c + "</h1><div>" + f.message + "</div>" + b);
//            f.customize && f.customize(b);
//            //setTimeout(function () {
//            //    f.autoPrint //&&
//            //        (h.print(), h.close())
//            //}, 250)
//        },
//        title: "*",
//        message: "",
//        exportOptions: {},
//        header: !0,
//        footer: !1,
//        autoPrint: !0,
//        customize: null
//    };
//    return i.Buttons
//});




/*!
 * Print button for Buttons and DataTables.
 * 2015 SpryMedia Ltd - datatables.net/license
 */

(function (factory) {
    if (typeof define === 'function' && define.amd) {
        // AMD
        define(['jquery', 'datatables.net', 'datatables.net-buttons'], function ($) {
            return factory($, window, document);
        });
    }
    else if (typeof exports === 'object') {
        // CommonJS
        module.exports = function (root, $) {
            if (!root) {
                root = window;
            }

            if (!$ || !$.fn.dataTable) {
                $ = require('datatables.net')(root, $).$;
            }

            if (!$.fn.dataTable.Buttons) {
                require('datatables.net-buttons')(root, $);
            }

            return factory($, root, root.document);
        };
    }
    else {
        // Browser
        factory(jQuery, window, document);
    }
}(function ($, window, document, undefined) {
    'use strict';
    var DataTable = $.fn.dataTable;


    var _link = document.createElement('a');

    /**
     * Convert a `link` tag's URL from a relative to an absolute address so it will
     * work correctly in the popup window which has no base URL.
     *
     * @param  {node}     el Element to convert
     */
    var _relToAbs = function (el) {
        var url;
        var clone = $(el).clone()[0];
        var linkHost;

        if (clone.nodeName.toLowerCase() === 'link') {
            _link.href = clone.href;
            linkHost = _link.host;

            // IE doesn't have a trailing slash on the host
            // Chrome has it on the pathname
            if (linkHost.indexOf('/') === -1 && _link.pathname.indexOf('/') !== 0) {
                linkHost += '/';
            }

            clone.href = _link.protocol + "//" + linkHost + _link.pathname + _link.search;
        }

        return clone.outerHTML;
    };


    DataTable.ext.buttons.print = {
        className: 'buttons-print',

        text: function (dt) {
            return dt.i18n('buttons.print', 'Print');
        },

        action: function (e, dt, button, config) {
            var data = dt.buttons.exportData(config.exportOptions);
            var addRow = function (d, tag) {
                var str = '<tr>';

                for (var i = 0, ien = d.length ; i < ien ; i++) {
                    str += '<' + tag + '>' + d[i] + '</' + tag + '>';
                }

                return str + '</tr>';
            };

            var pageId = 1;
            var html = "";
            var startIndex = 0;
            var dataCount = data.body.length;
            var displayLength = dt.context[0]._iDisplayLength;
            var ien;
            while (dataCount > 0) {
                // Construct a table for printing
                if (startIndex != 0) {
                    html += '<div style="page-break-before: always">';
                }
                html += '<table class="' + dt.table().node().className + '">';

                if (config.header) {
                    html += '<thead>' + addRow(data.header, 'th') + '</thead>';
                }
                if (dataCount <= displayLength) {
                    // ien = data.body.length
                    ien = dataCount;
                }
                else {
                    ien = displayLength;
                }

                var count = startIndex + ien;
                html += '<tbody>';
                for (var i = startIndex ; i < count; i++) {
                    html += addRow(data.body[i], 'td');
                }
                html += '</tbody>';

                if (config.footer) {
                    html += '<tfoot>' + addRow(data.footer, 'th') + '</tfoot>';
                }
                html += "</table><div>";

                if (typeof (LCID) != "undefined" && LCID == "1025" || LCID == "12289") {
                    html += "<div ><div class='dataTables_info' style='float:right' role='status' aria-live='polite'>" + resources_Showing + " <b>" + (startIndex + 1) + "</b> " + resources_To + " <b>" + count + "</b> " + resources_From + " <b>" + data.body.length + "</b> " + resources_Entries + "</div>";
                    html += "<div style='float:left;margin-left:20px'>" + resources_Page + " : <b>" + (pageId++) + "</b></div></div>"
                }
                else {
                    html += "<div ><div class='dataTables_info' style='float:left' role='status' aria-live='polite'>" + resources_Showing + " <b>" + (startIndex + 1) + "</b> " + resources_To + " <b>" + count + "</b> " + resources_From + " <b>" + data.body.length + "</b> " + resources_Entries + "</div>";
                    html += "<div style='float:right;margin-right:20px'>" + resources_Page + " : <b>" + (pageId++) + "</b></div></div>"
                }

                startIndex = count;
                dataCount = dataCount - ien;
            }




            // Open a new window for the printable table
            var win = window.open('', '');
            var title = config.title;

            if (typeof title === 'function') {
                title = title();
            }

            if (title.indexOf('*') !== -1) {
                title = title.replace('*', $('title').text());
            }

            win.document.close();

            // Inject the title and also a copy of the style and link tags from this
            // document so the table can retain its base styling. Note that we have
            // to use string manipulation as IE won't allow elements to be created
            // in the host document and then appended to the new window.
            var head = '<title>' + title + '</title>';
            $('style, link').each(function () {
                head += _relToAbs(this);
            });

            $(win.document.head).html(head);

            // Inject the table and other surrounding information
            $(win.document.body).html(
                '<h1>' + title + '</h1>' +
                '<div>' + config.message + '</div>' +
                html
            );

            if (config.customize) {
                config.customize(win);
            }

            setTimeout(function () {
                if (config.autoPrint) {
                    win.print(); // blocking - so close will not
                    win.close(); // execute until this is done
                }
            }, 250);
        },

        title: '*',

        message: '',

        exportOptions: {},

        header: true,

        footer: false,

        autoPrint: true,

        customize: null
    };


    return DataTable.Buttons;
}));