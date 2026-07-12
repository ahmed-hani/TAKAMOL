var EmptyPageView = function emptyPageView(container, id, scale, defaultViewport,
                                 linkService, renderingQueue, cache,
                                 pageSource, viewer) {

    this.id = id;
    this.renderingId = 'page' + id;

    this.rotation = 0;
    this.scale = scale || 1.0;
    this.viewport = defaultViewport;
    this.pdfPageRotate = defaultViewport.rotation;
    this.hasRestrictedScaling = false;

    this.linkService = linkService;
    this.renderingQueue = renderingQueue;
    this.cache = cache;
    this.pageSource = pageSource;
    this.viewer = viewer;

    this.renderingState = RenderingStates.INITIAL;
    this.resume = null;

    this.textLayer = null;

    this.zoomLayer = null;

    this.annotationLayer = null;

    var anchor = document.createElement('a');
    anchor.name = '' + this.id;

    var div = this.el = document.createElement('div');
    div.id = 'pageContainer' + this.id;
    div.className = 'page';
    div.style.width = Math.floor(this.viewport.width) + 'px';
    div.style.height = Math.floor(this.viewport.height) + 'px';

    container.appendChild(anchor);
    container.appendChild(div);

    this.setPdfPage = function pageViewSetPdfPage(pdfPage) {
        this.pdfPage = pdfPage;
        this.pdfPageRotate = pdfPage.rotate;
        var totalRotation = (this.rotation + this.pdfPageRotate) % 360;
        this.viewport = pdfPage.getViewport(this.scale * CSS_UNITS, totalRotation);
        this.stats = pdfPage.stats;
        this.reset();
    };

    this.destroy = function pageViewDestroy() {
        this.zoomLayer = null;
        this.reset();
        if (this.pdfPage) {
            this.pdfPage.destroy();
        }
    };

    this.reset = function pageViewReset(keepAnnotations) {
        if (this.renderTask) {
            this.renderTask.cancel();
        }
        this.resume = null;
        this.renderingState = RenderingStates.INITIAL;

        div.style.width = Math.floor(this.viewport.width) + 'px';
        div.style.height = Math.floor(this.viewport.height) + 'px';

        var childNodes = div.childNodes;
        for (var i = div.childNodes.length - 1; i >= 0; i--) {
            var node = childNodes[i];
            if ((this.zoomLayer && this.zoomLayer === node) ||
                (keepAnnotations && this.annotationLayer === node)) {
                continue;
            }
            div.removeChild(node);
        }
        div.removeAttribute('data-loaded');

        if (keepAnnotations) {
            if (this.annotationLayer) {
                // Hide annotationLayer until all elements are resized
                // so they are not displayed on the already-resized page
                this.annotationLayer.setAttribute('hidden', 'true');
            }
        } else {
            this.annotationLayer = null;
        }

        if (this.canvas) {
            // Zeroing the width and height causes Firefox to release graphics
            // resources immediately, which can greatly reduce memory consumption.
            this.canvas.width = 0;
            this.canvas.height = 0;
            delete this.canvas;
        }

        this.loadingIconDiv = document.createElement('div');
        this.loadingIconDiv.className = 'loadingIcon';
        div.appendChild(this.loadingIconDiv);
    };

    this.update = function pageViewUpdate(scale, rotation) {
        this.scale = scale || this.scale;

        if (typeof rotation !== 'undefined') {
            this.rotation = rotation;
        }

        var totalRotation = (this.rotation + this.pdfPageRotate) % 360;
        this.viewport = this.viewport.clone({
            scale: this.scale * CSS_UNITS,
            rotation: totalRotation
        });

        var isScalingRestricted = false;
        if (this.canvas && PDFJS.maxCanvasPixels > 0) {
            var ctx = this.canvas.getContext('2d');
            var outputScale = getOutputScale(ctx);
            var pixelsInViewport = this.viewport.width * this.viewport.height;
            var maxScale = Math.sqrt(PDFJS.maxCanvasPixels / pixelsInViewport);
            if (((Math.floor(this.viewport.width) * outputScale.sx) | 0) *
                ((Math.floor(this.viewport.height) * outputScale.sy) | 0) >
                PDFJS.maxCanvasPixels) {
                isScalingRestricted = true;
            }
        }

        if (this.canvas &&
            (PDFJS.useOnlyCssZoom ||
              (this.hasRestrictedScaling && isScalingRestricted))) {
            this.cssTransform(this.canvas, true);
            return;
        } else if (this.canvas && !this.zoomLayer) {
            this.zoomLayer = this.canvas.parentNode;
            this.zoomLayer.style.position = 'absolute';
        }
        if (this.zoomLayer) {
            this.cssTransform(this.zoomLayer.firstChild);
        }
        this.reset(true);
    };

    this.cssTransform = function pageCssTransform(canvas, redrawAnnotations) {
        // Scale canvas, canvas wrapper, and page container.
        var width = this.viewport.width;
        var height = this.viewport.height;
        canvas.style.width = canvas.parentNode.style.width = div.style.width =
            Math.floor(width) + 'px';
        canvas.style.height = canvas.parentNode.style.height = div.style.height =
            Math.floor(height) + 'px';
        // The canvas may have been originally rotated, so rotate relative to that.
        var relativeRotation = this.viewport.rotation - canvas._viewport.rotation;
        var absRotation = Math.abs(relativeRotation);
        var scaleX = 1, scaleY = 1;
        if (absRotation === 90 || absRotation === 270) {
            // Scale x and y because of the rotation.
            scaleX = height / width;
            scaleY = width / height;
        }
        var cssTransform = 'rotate(' + relativeRotation + 'deg) ' +
                           'scale(' + scaleX + ',' + scaleY + ')';
        CustomStyle.setProp('transform', canvas, cssTransform);

        if (this.textLayer) {
            // Rotating the text layer is more complicated since the divs inside the
            // the text layer are rotated.
            // TODO: This could probably be simplified by drawing the text layer in
            // one orientation then rotating overall.
            var textLayerViewport = this.textLayer.viewport;
            var textRelativeRotation = this.viewport.rotation -
                                       textLayerViewport.rotation;
            var textAbsRotation = Math.abs(textRelativeRotation);
            var scale = width / textLayerViewport.width;
            if (textAbsRotation === 90 || textAbsRotation === 270) {
                scale = width / textLayerViewport.height;
            }
            var textLayerDiv = this.textLayer.textLayerDiv;
            var transX, transY;
            switch (textAbsRotation) {
                case 0:
                    transX = transY = 0;
                    break;
                case 90:
                    transX = 0;
                    transY = '-' + textLayerDiv.style.height;
                    break;
                case 180:
                    transX = '-' + textLayerDiv.style.width;
                    transY = '-' + textLayerDiv.style.height;
                    break;
                case 270:
                    transX = '-' + textLayerDiv.style.width;
                    transY = 0;
                    break;
                default:
                    console.error('Bad rotation value.');
                    break;
            }
            CustomStyle.setProp('transform', textLayerDiv,
                                'rotate(' + textAbsRotation + 'deg) ' +
                                  'scale(' + scale + ', ' + scale + ') ' +
                                  'translate(' + transX + ', ' + transY + ')');
            CustomStyle.setProp('transformOrigin', textLayerDiv, '0% 0%');
        }

        if (redrawAnnotations && this.annotationLayer) {
            setupAnnotations(div, this.pdfPage, this.viewport);
        }
    };

    Object.defineProperty(this, 'width', {
        get: function PageView_getWidth() {
            return this.viewport.width;
        },
        enumerable: true
    });

    Object.defineProperty(this, 'height', {
        get: function PageView_getHeight() {
            return this.viewport.height;
        },
        enumerable: true
    });

    var self = this;

    function setupAnnotations(pageDiv, pdfPage, viewport) {

        function bindLink(link, dest) {
            link.href = linkService.getDestinationHash(dest);
            link.onclick = function pageViewSetupLinksOnclick() {
                if (dest) {
                    linkService.navigateTo(dest);
                }
                return false;
            };
            if (dest) {
                link.className = 'internalLink';
            }
        }

        function bindNamedAction(link, action) {
            link.href = linkService.getAnchorUrl('');
            link.onclick = function pageViewSetupNamedActionOnClick() {
                linkService.executeNamedAction(action);
                return false;
            };
            link.className = 'internalLink';
        }

        pdfPage.getAnnotations().then(function (annotationsData) {
            viewport = viewport.clone({ dontFlip: true });
            var transform = viewport.transform;
            var transformStr = 'matrix(' + transform.join(',') + ')';
            var data, element, i, ii;

            if (self.annotationLayer) {
                // If an annotationLayer already exists, refresh its children's
                // transformation matrices
                for (i = 0, ii = annotationsData.length; i < ii; i++) {
                    data = annotationsData[i];
                    element = self.annotationLayer.querySelector(
                      '[data-annotation-id="' + data.id + '"]');
                    if (element) {
                        CustomStyle.setProp('transform', element, transformStr);
                    }
                }
                // See this.reset()
                self.annotationLayer.removeAttribute('hidden');
            } else {
                for (i = 0, ii = annotationsData.length; i < ii; i++) {
                    data = annotationsData[i];
                    if (!data || !data.hasHtml) {
                        continue;
                    }

                    element = PDFJS.AnnotationUtils.getHtmlElement(data,
                                                                   pdfPage.commonObjs);
                    element.setAttribute('data-annotation-id', data.id);
                    mozL10n.translate(element);

                    var rect = data.rect;
                    var view = pdfPage.view;
                    rect = PDFJS.Util.normalizeRect([
                      rect[0],
                      view[3] - rect[1] + view[1],
                      rect[2],
                      view[3] - rect[3] + view[1]
                    ]);
                    element.style.left = rect[0] + 'px';
                    element.style.top = rect[1] + 'px';
                    element.style.position = 'absolute';

                    CustomStyle.setProp('transform', element, transformStr);
                    var transformOriginStr = -rect[0] + 'px ' + -rect[1] + 'px';
                    CustomStyle.setProp('transformOrigin', element, transformOriginStr);

                    if (data.subtype === 'Link' && !data.url) {
                        var link = element.getElementsByTagName('a')[0];
                        if (link) {
                            if (data.action) {
                                bindNamedAction(link, data.action);
                            } else {
                                bindLink(link, ('dest' in data) ? data.dest : null);
                            }
                        }
                    }

                    if (!self.annotationLayer) {
                        var annotationLayerDiv = document.createElement('div');
                        annotationLayerDiv.className = 'annotationLayer';
                        pageDiv.appendChild(annotationLayerDiv);
                        self.annotationLayer = annotationLayerDiv;
                    }

                    self.annotationLayer.appendChild(element);
                }
            }
        });
    }

    this.getPagePoint = function pageViewGetPagePoint(x, y) {
        return this.viewport.convertToPdfPoint(x, y);
    };

    this.draw = function pageviewDraw(callback) {
        var pdfPage = this.pdfPage;

        if (this.pagePdfPromise) {
            return;
        }
        if (!pdfPage) {
            var promise = this.pageSource.getPage();
            promise.then(function (pdfPage) {
                delete this.pagePdfPromise;
                this.setPdfPage(pdfPage);
                this.draw(callback);
            } .bind(this));
            this.pagePdfPromise = promise;
            return;
        }

        if (this.renderingState !== RenderingStates.INITIAL) {
            console.error('Must be in new state before drawing');
        }

        this.renderingState = RenderingStates.RUNNING;

        var viewport = this.viewport;

        div.innerHTML = "Deleted";

        if (self.loadingIconDiv) {
            div.removeChild(self.loadingIconDiv);
            delete self.loadingIconDiv;
        }

        // Rendering area
        var self = this;
        function pageViewDrawCallback(error) {
            // The renderTask may have been replaced by a new one, so only remove the
            // reference to the renderTask if it matches the one that is triggering
            // this callback.
            if (renderTask === self.renderTask) {
                self.renderTask = null;
            }

            if (error === 'cancelled') {
                return;
            }

            self.renderingState = RenderingStates.FINISHED;

            if (self.loadingIconDiv) {
                div.removeChild(self.loadingIconDiv);
                delete self.loadingIconDiv;
            }

            if (self.zoomLayer) {
                div.removeChild(self.zoomLayer);
                self.zoomLayer = null;
            }

            self.error = error;
            self.stats = pdfPage.stats;
            self.updateStats();
            if (self.onAfterDraw) {
                self.onAfterDraw();
            }

            var event = document.createEvent('CustomEvent');
            event.initCustomEvent('pagerender', true, true, {
                pageNumber: pdfPage.pageNumber
            });
            div.dispatchEvent(event);

            callback();
        }

        var renderContext = {
            canvasContext: ctx,
            viewport: this.viewport,
            // intent: 'default', // === 'display'
            continueCallback: function pdfViewcContinueCallback(cont) {
                if (!self.renderingQueue.isHighestPriority(self)) {
                    self.renderingState = RenderingStates.PAUSED;
                    self.resume = function resumeCallback() {
                        self.renderingState = RenderingStates.RUNNING;
                        cont();
                    };
                    return;
                }
                cont();
            }
        };
        var renderTask = this.renderTask = this.pdfPage.render(renderContext);

        this.renderTask.promise.then(
          function pdfPageRenderCallback() {
              pageViewDrawCallback(null);
              if (textLayer) {
                  self.pdfPage.getTextContent().then(
                    function textContentResolved(textContent) {
                        textLayer.setTextContent(textContent);
                    }
                  );
              }
          },
          function pdfPageRenderError(error) {
              pageViewDrawCallback(error);
          }
        );

        setupAnnotations(div, pdfPage, this.viewport);
        div.setAttribute('data-loaded', true);

        // Add the page to the cache at the start of drawing. That way it can be
        // evicted from the cache and destroyed even if we pause its rendering.
        cache.push(this);

        //STH: after the text layer is created, add the annotations to it using the saved array

        $(draggableDivArray).each(function () {
            //$(".textLayer").append(this);
            $("#pageContainer" + (parseInt($(this).attr("tabIndex")))).children(".textLayer").append(this);
            $(this).draggable({
                containment: $("#pageContainer" + (parseInt($(this).attr("tabIndex")))),
                cursor: "move"
            });

            $(this).children(".ui-widget-content").resizable();
        });
    };

    this.beforePrint = function pageViewBeforePrint() {
        var pdfPage = this.pdfPage;

        var viewport = pdfPage.getViewport(1);
        // Use the same hack we use for high dpi displays for printing to get better
        // output until bug 811002 is fixed in FF.
        var PRINT_OUTPUT_SCALE = 2;
        var canvas = document.createElement('canvas');
        canvas.width = Math.floor(viewport.width) * PRINT_OUTPUT_SCALE;
        canvas.height = Math.floor(viewport.height) * PRINT_OUTPUT_SCALE;
        canvas.style.width = (PRINT_OUTPUT_SCALE * viewport.width) + 'pt';
        canvas.style.height = (PRINT_OUTPUT_SCALE * viewport.height) + 'pt';
        var cssScale = 'scale(' + (1 / PRINT_OUTPUT_SCALE) + ', ' +
                                  (1 / PRINT_OUTPUT_SCALE) + ')';
        CustomStyle.setProp('transform', canvas, cssScale);
        CustomStyle.setProp('transformOrigin', canvas, '0% 0%');

        var printContainer = document.getElementById('printContainer');
        var canvasWrapper = document.createElement('div');
        canvasWrapper.style.width = viewport.width + 'pt';
        canvasWrapper.style.height = viewport.height + 'pt';
        canvasWrapper.appendChild(canvas);
        printContainer.appendChild(canvasWrapper);

        canvas.mozPrintCallback = function (obj) {
            var ctx = obj.context;

            ctx.save();
            ctx.fillStyle = 'rgb(255, 255, 255)';
            ctx.fillRect(0, 0, canvas.width, canvas.height);
            ctx.restore();
            ctx.scale(PRINT_OUTPUT_SCALE, PRINT_OUTPUT_SCALE);

            var renderContext = {
                canvasContext: ctx,
                viewport: viewport,
                intent: 'print'
            };

            pdfPage.render(renderContext).promise.then(function () {
                // Tell the printEngine that rendering this canvas/page has finished.
                obj.done();
            }, function (error) {
                console.error(error);
                // Tell the printEngine that rendering this canvas/page has failed.
                // This will make the print proces stop.
                if ('abort' in obj) {
                    obj.abort();
                } else {
                    obj.done();
                }
            });
        };
    };

    this.updateStats = function pageViewUpdateStats() {
        if (!this.stats) {
            return;
        }

        if (PDFJS.pdfBug && Stats.enabled) {
            var stats = this.stats;
            Stats.add(this.id, stats);
        }
    };

}

function InsertPageAtIndex(index, imageName, newPageIndex) {

    if (!newPageIndex) {
        //this is a new page >> increment the number of pages after real page
        if (NumberOfPagesAfterRealPage[index]) {
            NumberOfPagesAfterRealPage[index] = parseInt(NumberOfPagesAfterRealPage[index]) + 1;
        }
        else {
            NumberOfPagesAfterRealPage[index] = 1;
        }

        newPageIndex = index + ".";
        newPageIndex = newPageIndex + NumberOfPagesAfterRealPage[index];
    }

    var pageView = PDFViewArray[(index == 0 ? 0 : (index - 1))];
    var realPageAbove = index == 0 ? document.getElementById("pageContainer" + (index + 1)) : document.getElementById("pageContainer" + index);

    var a = document.createElement('a');
    a.name = newPageIndex;

    if (index == 0) {
        $(a).insertBefore($(realPageAbove));
    }
    else {
        $(a).insertAfter($(realPageAbove));
    }

    var div = document.createElement('div');
    div.id = 'pageContainer' + newPageIndex;
    div.className = "page";

    $(div).css("width", pageView.el.style.width);
    $(div).css("height", pageView.el.style.height);

    //-------------------------------------------Replacement Div
    var replacementDiv = document.createElement('div');
    replacementDiv.className = 'textLayer';
    replacementDiv.style.width = div.style.width;
    replacementDiv.style.height = div.style.height;
    replacementDiv.style.left = "0px";
    replacementDiv.style.top = "0px";

    //--------------------------------------------Image
    var img = document.createElement('img');
    img.src = imageName;
    $(img).css("width", pageView.el.style.width);
    $(img).css("height", pageView.el.style.height);
    $(img).css("top", "0px");
    $(img).css("left", "0px");

    //--------------------------------------------------//
    img.addEventListener("click", function (e) {
        if (document.getElementById("hd_AnnotationIndex").value > -1) {
            var newAnnoation = AddAnnotationObject(e, newPageIndex, replacementDiv, AnnotationsArray);
            DrawAnnotationObject(newAnnoation, $(replacementDiv));
        }
    }, true);

    replacementDiv.appendChild(img);
    div.appendChild(replacementDiv);

    AddedPageDiv = replacementDiv;
    AddedPagesDictionary.pagesById[newPageIndex] = replacementDiv;

    if (!AddedPagesDictionary.pagesIndexes) {
        AddedPagesDictionary.pagesIndexes = new Array();
    }
    AddedPagesDictionary.pagesIndexes.push(newPageIndex);

    $(div).insertAfter($(a));

    AddedPagesDictionary.pages.push({ pageViewDiv: div, divInnerHtml: div.innerHTML, divBefore: pageView.el, realBeforeIndex: index - 1, newPageIndex: newPageIndex, pageViewImage: imageName });

    //--------------------------------->>add the page's annotations if any
    var pageAnnotationsArray = (AnnotationsArray["'" + newPageIndex + "'"]);
    if (pageAnnotationsArray) {
        for (var index = pageAnnotationsArray.length - 1; index >= 0; index--) {
            var annotation = pageAnnotationsArray[index];
            DrawAnnotationObject(annotation, $(replacementDiv));
        }
    }
    return newPageIndex;
}

//--------------ACTION MENU

function PerformPageAction(actionType) {
    document.getElementById('hd_PageActionType').value = actionType;
    TriggerBrowse(); return false;
}

function AddFileUnder() {

    //---NGH >> check if there is any edited page >> if so, alert 'unsaved changes will be lost'
    var unsavedActions = false;

    if (AddedPagesDictionary.pages.length > 0) {//---NGH >> there is added pages
        unsavedActions = true;
    }
    else {
        for (var pageIndex in PageContentDictionary) {
            var page = PageContentDictionary[pageIndex];
            if (!page.IsOriginal) {
                unsavedActions = true;
                break;
            }
        }
    }
    if (unsavedActions) {
        //window.parent.ShowConfirmation("", "Unsaved changes will be lost. Proceed?", "document.getElementById('" + window.frameElement.id + "').contentWindow.DisplayInsertFilePopup()", '');
        DisplayInsertFilePopup();
    }
    else {
        DisplayInsertFilePopup();
    }
}

function DisplayInsertFilePopup() {

    var menu = document.getElementById('pageactionbar');
    menu.classList.add('hidden');

    var homePage = GetDesignParent(window.parent.document.location.pathname.match(/[^\/]+$/)[0]);

    var pageNumber = document.getElementById('pageactionbar').pageNumber;
    if ($("#hd_CanEditPdfPages").val() == "true")
        var queryString = "CategoryName=&Type=AppendFileToPdf&DocumentUrl=" + document.getElementById("hd_CurrentDocumentUrl").value + "&PageIndex=" + pageNumber;
    else
        var queryString = "Type=Attachments&RECKEY=CTS_DOCUMENTS.DOC_ID=" + $("#hd_DocumentId").val() + "&DocId=" + $("#hd_DocumentId").val();
    homePage.LoadDynamicWindow("btn_Attach", queryString);
}

function AddCorrespondencesUnder() {

    //---NGH >> check if there is any edited page >> if so, alert 'unsaved changes will be lost'
    var unsavedActions = false;

    if (AddedPagesDictionary.pages.length > 0) {//---NGH >> there is added pages
        unsavedActions = true;
    }
    else {
        for (var pageIndex in PageContentDictionary) {
            var page = PageContentDictionary[pageIndex];
            if (!page.IsOriginal) {
                unsavedActions = true;
                break;
            }
        }
    }
    if (unsavedActions) {
        //window.parent.ShowConfirmation("", "Unsaved changes will be lost. Proceed?", "document.getElementById('" + window.frameElement.id + "').contentWindow.DisplayInsertFilePopup()", '');
        DisplayInsertFilePopup();
    }
    else {
        DisplayInsertCorrespondencePopup();
    }
}

function DisplayInsertCorrespondencePopup() {

    var menu = document.getElementById('pageactionbar');
    menu.classList.add('hidden');

    var homePage = GetDesignParent(window.parent.document.location.pathname.match(/[^\/]+$/)[0]);

    var pageNumber = document.getElementById('pageactionbar').pageNumber;
    var queryString = "VIEWNAME=DocumentInboxAdvancedSearch&DSNAME=appdb&FromViewer=true&DocumentId=" + document.getElementById("hd_DocumentId").value;

    homePage.LoadDynamicWindow("btn_Search", queryString);
}

function dismissUploadPdfPopup(fileAddedAfterIndex, numberOfAddedPages) {
    PageContentDictionary = {};
    AddedPagesDictionary = {}; //contains the new pages (add page above, add page under)
    AddedPagesDictionary.pages = new Array();
    AddedPagesDictionary.pagesIndexes = new Array();
    AddedPagesDictionary.pagesById = {};
    //-----------//

    var home = GetDesignParent("Home.aspx").document;
    var window = home.getElementById("wnd_OpenDraftDoc");
    if (window == null)
        window = home.getElementById("wnd_OpenNewDoc");
    var content = window.firstChild;
    var iframe = ($(content).find(".b-iframe"))[0];
    var attachWindow = iframe.contentDocument.getElementById("wnd_Attach"); ;
    var closeButton = $(attachWindow).find(".window_close");
    closeButton.click();

    UpdateAnnotationsPages(fileAddedAfterIndex, numberOfAddedPages);
    PDFViewerApplication.open(document.getElementById("hd_CurrentDocumentUrl").value, 0);
    document.getElementById("hd_ShouldUploadFileToSP").value = "true";
}

function AddPageAbove(pageNumber, imageName) {

    if (!pageNumber) {
        pageNumber = document.getElementById('pageactionbar').pageNumber - 1;
    }
    else {
        pageNumber = pageNumber - 1;
    }
    if (!imageName) {
        imageName = document.getElementById('hd_UploadedImageName').value;
    }
    var menu = document.getElementById('pageactionbar');
    menu.classList.add('hidden');

    var newPageNumber = InsertPageAtIndex(pageNumber, imageName);
    AddNewPageThumbnail(pageNumber, newPageNumber, imageName);
}

function AddPageUnder(pageNumber, imageName) {

    if (!pageNumber) {
        pageNumber = document.getElementById('pageactionbar').pageNumber;
    }

    if (!imageName) {
        imageName = document.getElementById('hd_UploadedImageName').value;
    }

    var menu = document.getElementById('pageactionbar');
    menu.classList.add('hidden');

    var newPageNumber = InsertPageAtIndex(pageNumber, imageName);

    AddNewPageThumbnail(pageNumber, newPageNumber, imageName);
}

function AddNewPageThumbnail(pageNumber, newPageNumber, imageName) {//pageNumber >> real pdf page number -- newPageNumber >> added page index

    //-------------------Thumbnail
    var hrefIndex = pageNumber == 0 ? 1 : pageNumber;

    var pdfThumbnailHref = $('a[href="#page=' + hrefIndex + '"]');
    var thumbnailcontainer = document.getElementById('thumbnailContainer' + pageNumber);
    var thumbnailSelectionRing = $(pdfThumbnailHref).children('.thumbnailSelectionRing').children('.thumbnailImage');

    var width;
    var height;
    var left;

    var newHref = document.createElement('a');
    newHref.id = "pageAnchor";
    newHref.href = "#page=" + newPageNumber;
    newHref.title = "New Page";
    newHref.onclick = function stopNavigation() {
        PdfViewerLinkService.page = newPageNumber;
        return false;
    };

    if (pageNumber == 0) {
        $(newHref).insertBefore($(pdfThumbnailHref))
    }
    else {
        $(newHref).insertAfter($(pdfThumbnailHref));
    }

    switch (pageNumber) {
        case 0:
            var plusThumbnailcontainer = document.getElementById('thumbnailContainer' + (pageNumber + 1));

            width = $(plusThumbnailcontainer).width();
            height = $(plusThumbnailcontainer).height();
            left = $(plusThumbnailcontainer).offset().left;
            break;
        case 16:
            var minusThumbnailcontainer = document.getElementById('thumbnailContainer' + (pageNumber - 1));

            width = $(minusThumbnailcontainer).width();
            height = $(minusThumbnailcontainer).height();
            left = $(minusThumbnailcontainer).offset().left;
            break;
        default:
            width = $(thumbnailcontainer).width();
            height = $(thumbnailcontainer).height();
            left = $(thumbnailcontainer).offset().left;
    }

    var newThumbnailcontainer = document.createElement("div");
    newThumbnailcontainer.className = "thumbnail";
    newThumbnailcontainer.id = "newThumbnailContainer" + newPageNumber;
    $(newThumbnailcontainer).css("width", width);
    $(newThumbnailcontainer).css("height", height);
    $(newThumbnailcontainer).css("left", left);

    $(newHref).append(newThumbnailcontainer);

    var newThumbnailSelectionRing = document.createElement('div');
    newThumbnailSelectionRing.className = "thumbnailSelectionRing";
    $(newThumbnailSelectionRing).css("float", "left");
    $(newThumbnailcontainer).append(newThumbnailSelectionRing);

    var newThumbnailImageContainer = document.createElement("div");
    newThumbnailImageContainer.id = "newThumbnailImageContainer" + newPageNumber;

    var newThumbnailImage = document.createElement("IMG");
    newThumbnailImage.id = "newThumbnailImage";
    newThumbnailImage.className = "thumbnailImage";
    newThumbnailImage.src = imageName;
    $(newThumbnailImage).css("top", $(newThumbnailcontainer).offset().top);
    $(newThumbnailImage).css("left", $(newThumbnailcontainer).offset().left);
    $(newThumbnailImage).css("width", $(newThumbnailcontainer).width() - 14);
    $(newThumbnailImage).css("height", $(newThumbnailcontainer).height() - 14);
    $(newThumbnailImage).css("float", "left");
    $(newThumbnailImage).css("background-color", "white");

    //----------------------------Add reset button
    overlay = document.createElement("div");
    overlay.id = "newThumbnailOverlay" + newPageNumber;
    $(overlay).css("width", $(newThumbnailcontainer).width() + 2);
    $(overlay).css("height", $(newThumbnailcontainer).height() + 2);
    $(overlay).css("padding", "0px");
    $(overlay).css("background-color", "#eee");
    $(overlay).css("position", "absolute");
    $(overlay).css("float", "left");
    $(overlay).css("opacity", "0.3");

    var buttonContainer = document.createElement("div");
    buttonContainer.id = "buttonContainer" + pageNumber;
    $(buttonContainer).css("width", $(newThumbnailcontainer).width() + 2);
    $(buttonContainer).css("height", $(newThumbnailcontainer).height() + 2);
    $(buttonContainer).css("padding", "0px");
    $(buttonContainer).css("background-color", "transparent");
    $(buttonContainer).css("position", "absolute");
    $(buttonContainer).css("float", "left");

    var removeButton = document.createElement("IMG");
    removeButton.id = "newThumbnailremoveButton" + newPageNumber;
    removeButton.src = "../../Images/remove.png";
    $(removeButton).css("margin", "50% 36%");
    $(removeButton).css("width", "30px");
    removeButton.addEventListener("click", function () {
        RemoveAddedPage(newPageNumber);
    });
    $(buttonContainer).append(removeButton);

    $(newThumbnailImageContainer).append(newThumbnailImage);
    $(newThumbnailSelectionRing).append(newThumbnailImageContainer);
    $(newThumbnailcontainer).append(overlay);
    $(newThumbnailcontainer).append(buttonContainer);

    //---------------------------------->> on right click
    var mainObject = $('object[searchId^="mainObject"]');

    newHref.addEventListener('contextmenu', function (ev) {

        ev.preventDefault();

        mainObject.pageactionbar = new PDFActionBar({
            bar: document.getElementById('pageactionbar'),
            toggleButton: document.getElementById('pageAnchor')
        });

        $(document.getElementById('pageactionbar')).css("width", "122px");

        document.getElementById('pageactionbar').pageNumber = newPageNumber;

        var offset = $(newThumbnailcontainer).offset();

        $(document.getElementById('pageactionbar')).css("top", (offset.top + 10) + "px");
        $(document.getElementById('pageactionbar')).children('.originalPageButton').css('display', 'none');

        mainObject.pageactionbar.toggle();
        mainObject.pageactionbar.opened = true;

        return false;

    }, false);
}

function RemoveAddedPage(newPageNumber) {
    var newPageContainer = document.getElementById("pageContainer" + newPageNumber);
    $(newPageContainer).css("display", "none");

    var thumbnailcontainer = document.getElementById("newThumbnailContainer" + newPageNumber);
    $(thumbnailcontainer).css("display", "none");

    AddedPagesDictionary.pagesById[newPageNumber] = null;

    var pageIndex = AddedPagesDictionary.pagesIndexes.indexOf(newPageNumber);
    AddedPagesDictionary.pagesIndexes.splice(pageIndex, 1);
}

function Replace(pageNumber, replacementImageName) {
    if (!pageNumber) {
        pageNumber = document.getElementById('pageactionbar').pageNumber;

        //if this method is called on replace page and not on refresh replaced page >>> remove original page's annotations
        $(AnnotationsArray["'" + pageNumber + "'"]).each(function () {
            this.Hidden = true; //hide the annotations
            if (this.DIV) {//if the page has loaded
                this.DIV.remove(); //remove their divs from the page
            }
        });
    }

    if (PageContentDictionary[pageNumber] && PageContentDictionary[pageNumber].IsRotated)//if the real page is rotated >> now it is replaced >> remove rotation on the real page
    {
        RotatePage(pageNumber);
    }
    if (!replacementImageName) {
        replacementImageName = document.getElementById('hd_UploadedImageName').value;
    }
    var menu = document.getElementById('pageactionbar');
    menu.classList.add('hidden');
    //---------------------------//
    CancelReplace(pageNumber);
    CancelDelete(pageNumber);
    //---------------------------//
    var div = document.getElementById('pageContainer' + pageNumber);
    var pageContent = $(div).children('.canvasWrapper');
    $(pageContent).css("display", "none");

    var img = document.createElement('img');
    img.src = replacementImageName;
    img.id = "replacementImage";
    $(img).css("width", div.style.width);
    $(img).css("height", div.style.height);
    $(img).css("top", "0px");
    $(img).css("left", "0px");

    div.appendChild(img);

    if (PageContentDictionary[pageNumber]) {//the page has loaded earlier
        PageContentDictionary[pageNumber].IsReplaced = true;
        PageContentDictionary[pageNumber].IsOriginal = false;
        PageContentDictionary[pageNumber].DivInnerHtml = div.innerHTML;
        PageContentDictionary[pageNumber].ReplacementImageName = replacementImageName;
    }
    else {//the page did not load yet
        PageContentDictionary[pageNumber] = { DivInnerHtml: div.innerHTML, IsOriginal: false, IsReplaced: true, IsDeleted: false };
    }
    //-------------------Thumbnail

    var thumbnailContainer = document.getElementById('thumbnailContainer' + pageNumber);
    var thumbnailSelectionRing = $(thumbnailContainer).children('.thumbnailSelectionRing');

    var oldThumbnailId = 'thumbnail' + pageNumber;
    var oldThumbnailCanvas = document.getElementById(oldThumbnailId);
    $(oldThumbnailCanvas).css("float", "left");

    var newThumbnailContainer = document.createElement("div");
    newThumbnailContainer.id = 'newThumbnailContainer' + pageNumber;

    var newThumbnailImage = document.createElement("IMG");
    newThumbnailImage.id = "newThumbnailImage";
    newThumbnailImage.className = "thumbnailImage";
    newThumbnailImage.src = replacementImageName;
    $(newThumbnailImage).css("width", $(oldThumbnailCanvas).width());
    $(newThumbnailImage).css("height", $(oldThumbnailCanvas).height());
    $(newThumbnailImage).css("float", "left");
    $(newThumbnailImage).css("background-color", "white");

    //----------------------------Add reset button
    overlay = document.createElement("div");
    overlay.id = "newThumbnailOverlay" + pageNumber;
    $(overlay).css("width", $(oldThumbnailCanvas).width() + 2);
    $(overlay).css("height", $(oldThumbnailCanvas).height() + 2);
    $(overlay).css("padding", "0px");
    $(overlay).css("background-color", "#eee");
    $(overlay).css("position", "absolute");
    $(overlay).css("float", "left");
    $(overlay).css("opacity", "0.7");

    var buttonContainer = document.createElement("div");
    buttonContainer.id = "buttonContainer" + pageNumber;
    $(buttonContainer).css("width", $(oldThumbnailCanvas).width() + 2);
    $(buttonContainer).css("height", $(oldThumbnailCanvas).height() + 2);
    $(buttonContainer).css("padding", "0px");
    $(buttonContainer).css("background-color", "transparent");
    $(buttonContainer).css("position", "absolute");
    $(buttonContainer).css("float", "left");

    var resetButton = document.createElement("IMG");
    resetButton.id = "thumbnailResetButton" + pageNumber;
    resetButton.src = "../../Images/reset.png";
    $(resetButton).css("margin", "50% 36%");
    $(resetButton).css("width", "30px");
    $(resetButton).css("height", "30px");
    resetButton.addEventListener("click", function () {

        CancelReplace(pageNumber);
    });
    $(buttonContainer).append(resetButton);
    $(oldThumbnailCanvas).css("display", "none");
    $(newThumbnailContainer).append(newThumbnailImage);
    $(thumbnailSelectionRing).append(newThumbnailContainer);
    $(thumbnailSelectionRing).append(overlay);
    $(thumbnailSelectionRing).append(buttonContainer);
}

function CancelReplace(pageNumber) {
    try {
        if (PageContentDictionary[pageNumber].IsReplaced) {
            var div = document.getElementById('pageContainer' + pageNumber);

            $(div).children("#replacementImage").remove();
            $(div).children(".canvasWrapper").css("display", "block");

            var oldThumbnailCanvas = document.getElementById('thumbnail' + pageNumber);
            $(oldThumbnailCanvas).css("display", "block");

            var newThumbnailContainer = document.getElementById('newThumbnailContainer' + pageNumber);
            $(newThumbnailContainer).remove();

            $("#newThumbnailOverlay" + pageNumber).remove();
            $("#buttonContainer" + pageNumber).remove();

            var pageAnnotationsArray = (AnnotationsArray["'" + pageNumber + "'"]);
            if (pageAnnotationsArray) {
                for (var index = pageAnnotationsArray.length - 1; index >= 0; index--) {
                    var annotation = pageAnnotationsArray[index];
                    if (!annotation.Hidden) {//annotations added when the page was replaced >> remove them from the annotations array and remove their divs from the page
                        annotation.DIV.remove(); //remove their divs from the page
                        pageAnnotationsArray.splice(index, 1);
                    }
                    else {//the annotations were added to the real page before replace and it is now hidden >> show it again
                        annotation.Hidden = false;
                        DrawAnnotationObject(annotation, $(div).children(".textLayer"));
                    }
                }
            }
            PageContentDictionary[pageNumber].IsReplaced = false;
            PageContentDictionary[pageNumber].IsOriginal = true;
        }
    } catch (e) {

    }
}

function Delete(pageNumber) {

    if (!pageNumber) {
        pageNumber = document.getElementById('pageactionbar').pageNumber;

        //if this method is called on delete page and not on refresh deleted page >>> remove original page's annotations
        $(AnnotationsArray["'" + pageNumber + "'"]).each(function () {
            this.Hidden = true; //hide the annotations
            this.DIV.remove(); //remove their divs from the page
        });
    }

    var menu = document.getElementById('pageactionbar');
    menu.classList.add('hidden');
    //---------------------------//
    CancelReplace(pageNumber);
    CancelDelete(pageNumber);
    //---------------------------//
    var div = document.getElementById('pageContainer' + pageNumber);
    var pageContent = $(div).children('.canvasWrapper');
    $(pageContent).css("display", "none");

    var messageDiv = document.createElement("div");
    messageDiv.id = "messageDiv";
    messageDiv.innerHTML = "Page " + pageNumber + " Deleted";
    $(messageDiv).css("font", "verdana");
    $(messageDiv).css("text-align", "center");
    $(messageDiv).css("font-size", "20px");
    $(messageDiv).css("padding-top", $(div).height() / 3);
    $(div).append(messageDiv);

    if (PageContentDictionary[pageNumber]) {//the page has loaded earlier
        PageContentDictionary[pageNumber].IsReplaced = false;
        PageContentDictionary[pageNumber].IsOriginal = false;
        PageContentDictionary[pageNumber].IsDeleted = true;
    }
    else {//the page did not load yet
        PageContentDictionary[pageNumber] = { DivInnerHtml: div.innerHTML, IsOriginal: false, IsReplaced: false, IsDeleted: true };
    }
    //---------------------------------//
    //-------------------Thumbnail
    var overlay = document.getElementById("thumbnailOverlay" + pageNumber);

    if (!overlay) {
        var thumbnailContainer = document.getElementById('thumbnailContainer' + pageNumber);
        var thumbnailSelectionRing = $(thumbnailContainer).children('.thumbnailSelectionRing');

        var oldThumbnailCanvas = document.getElementById('thumbnail' + pageNumber);
        $(oldThumbnailCanvas).css("float", "left");

        //----------------------------Add reset button
        overlay = document.createElement("div");
        overlay.id = "thumbnailOverlay" + pageNumber;
        $(overlay).css("width", $(oldThumbnailCanvas).width() + 2);
        $(overlay).css("height", $(oldThumbnailCanvas).height() + 2);
        $(overlay).css("padding", "0px");
        $(overlay).css("background-color", "#0a0a0a");
        $(overlay).css("position", "absolute");
        $(overlay).css("float", "left");
        $(overlay).css("opacity", "0.7");

        var buttonContainer = document.createElement("div");
        buttonContainer.id = "buttonContainer" + pageNumber;
        $(buttonContainer).css("width", $(oldThumbnailCanvas).width() + 2);
        $(buttonContainer).css("height", $(oldThumbnailCanvas).height() + 2);
        $(buttonContainer).css("padding", "0px");
        $(buttonContainer).css("background-color", "transparent");
        $(buttonContainer).css("position", "absolute");
        $(buttonContainer).css("float", "left");

        var resetButton = document.createElement("IMG");
        resetButton.id = "thumbnailResetButton" + pageNumber;
        resetButton.src = "../../Images/reset.png";
        $(resetButton).css("margin", "50% 36%");
        $(resetButton).css("width", "30px");
        $(resetButton).css("height", "30px");
        resetButton.addEventListener("click", function () {

            CancelDelete(pageNumber);
        });
        $(buttonContainer).append(resetButton);
        $(thumbnailSelectionRing).append(overlay);
        $(thumbnailSelectionRing).append(buttonContainer);
    }
}

function CancelDelete(pageNumber) {
    try {
        if (PageContentDictionary[pageNumber].IsDeleted) {
            var div = document.getElementById('pageContainer' + pageNumber);
            var pageContent = $(div).children('.canvasWrapper');

            $(pageContent).css("display", "block");

            var messageDiv = $(div).children("#messageDiv");
            $(messageDiv).remove();

            $("#thumbnailOverlay" + pageNumber).remove();
            $("#buttonContainer" + pageNumber).remove();

            var pageAnnotationsArray = (AnnotationsArray["'" + pageNumber + "'"]);
            if (pageAnnotationsArray) {
                for (var index = pageAnnotationsArray.length - 1; index >= 0; index--) {
                    var annotation = pageAnnotationsArray[index];
                    if (annotation.Hidden) {//the annotations were added to the real page before delete and it is now hidden >> show it again
                        annotation.Hidden = false;
                        DrawAnnotationObject(annotation, $(div).children(".textLayer"));
                    }
                }
            }

            PageContentDictionary[pageNumber].IsReplaced = false;
            PageContentDictionary[pageNumber].IsOriginal = true;
            PageContentDictionary[pageNumber].IsDeleted = false;
        }
    } catch (e) {

    }
}

function Rotate(clockwise) {
    var menu = document.getElementById('pageactionbar');
    menu.classList.add('hidden');

    var pageNumber = document.getElementById('pageactionbar').pageNumber;
    RotatePage(pageNumber);
}

function RotatePage(pageNumber) {
    var menu = document.getElementById('pageactionbar');

    var div = document.getElementById('pageContainer' + pageNumber);
    var currentRotationDegrees = getRotationDegrees($(div));
    var angel = 0;
    var degree = 0;
    var width = div.clientWidth;
    var height = div.clientHeight;

    degree = currentRotationDegrees + 180;

    $(div).rotate(degree);
    //---------------------------------//
    var thumbnailContainer;

    if (pageNumber % 1 === 0) {
        thumbnailContainer = document.getElementById('thumbnailContainer' + pageNumber);
    }
    else {
        thumbnailContainer = document.getElementById('newThumbnailContainer' + pageNumber);
    }
    $(thumbnailContainer).rotate(degree);

    var pageData;
    if (PageContentDictionary[pageNumber]) {
        pageData = PageContentDictionary[pageNumber];
    }
    else {
        pageData = AddedPagesDictionary.pagesById[pageNumber];
    }
    pageData.IsRotated = !pageData.IsRotated;
}

function Flip(type) {
    var pageNumber = document.getElementById('pageactionbar').pageNumber;
    var menu = document.getElementById('pageactionbar');
    var div = document.getElementById('pageContainer' + pageNumber);

    var currentRotationDegrees = getRotationDegrees($(div));
    $(div).flip(type);
    //---------------------------------//
    var thumbnailContainer;
    if (pageNumber % 1 === 0) {
        thumbnailContainer = document.getElementById('thumbnailContainer' + pageNumber);
    }
    else {
        thumbnailContainer = document.getElementById('newThumbnailContainer' + pageNumber);
    }
    $(thumbnailContainer).flip(type);
}

//-------------------------------------Rotation/Flip methods
function getRotationDegrees(obj) {
    var matrix = obj.css("-webkit-transform") ||
    obj.css("-moz-transform") ||
    obj.css("-ms-transform") ||
    obj.css("-o-transform") ||
    obj.css("transform");
    if (matrix !== 'none') {
        var values = matrix.split('(')[1].split(')')[0].split(',');
        var a = values[0];
        var b = values[1];
        var angle = Math.round(Math.atan2(b, a) * (180 / Math.PI));
    } else { var angle = 0; }
    return (angle < 0) ? angle + 360 : angle;
}

jQuery.fn.rotate = function (degrees) {
    $(this).css({
        '-webkit-transform': 'rotate(' + degrees + 'deg)',
        '-moz-transform': 'rotate(' + degrees + 'deg)',
        '-ms-transform': 'rotate(' + degrees + 'deg)',
        'transform': 'rotate(' + degrees + 'deg)'
    });
    return $(this);
};

jQuery.fn.flip = function (type) {
    var className = $(this).attr('class');

    switch (type) {

        case 'Horizontal':
            if (className.indexOf("flippedH") > -1) {

                $(this).removeClass("flippedH");

                $(this).css({
                    'transform': 'scale(1, 1)',
                    '-moz-transform': 'scale(1, 1)',
                    '-webkit-transform': 'scale(1, 1)',
                    '-ms-transform': 'scale(1, 1)',
                    '-o-transform': 'scale(1, 1)',
                    '-khtml-transform': 'scale(1, 1)',
                    'filter': 'FlipH',
                    '-ms-filter': "FlipH"
                });
            }
            else {
                $(this).addClass("flippedH");

                $(this).css({
                    'transform': 'scale(-1, 1)',
                    '-moz-transform': 'scale(-1, 1)',
                    '-webkit-transform': 'scale(-1, 1)',
                    '-ms-transform': 'scale(-1, 1)',
                    '-o-transform': 'scale(-1, 1)',
                    '-khtml-transform': 'scale(-1, 1)',
                    'filter': 'FlipH',
                    '-ms-filter': "FlipH"
                });
            }
            break;
        case 'Vertical':
            if (className.indexOf("flippedV") > -1) {

                $(this).removeClass("flippedV");

                $(this).css({
                    'transform': 'scale(1, 1)',
                    '-moz-transform': 'scale(1, 1)',
                    '-webkit-transform': 'scale(1, 1)',
                    '-ms-transform': 'scale(1, 1)',
                    '-o-transform': 'scale(1, 1)',
                    '-khtml-transform': 'scale(1, 1)',
                    'filter': 'FlipV',
                    '-ms-filter': "FlipV"
                });
            }
            else {
                $(this).addClass("flippedV");

                $(this).css({
                    'transform': 'scale(1, -1)',
                    '-moz-transform': 'scale(1, -1)',
                    '-webkit-transform': 'scale(1, -1)',
                    '-ms-transform': 'scale(1, -1)',
                    '-o-transform': 'scale(1, -1)',
                    '-khtml-transform': 'scale(1, -1)',
                    'filter': 'FlipV',
                    '-ms-filter': "FlipV"
                });
            }

            break;
        default:
    }
    return $(this);
};

//------------------------------------------Upload methods
TriggerBrowse = function (pageActionType) {
    document.getElementById('btn_Upload').click();
}

function hasExtension(fileName, exts) {
    return (new RegExp('(' + exts.join('|').replace(/\./g, '\\.') + ')$')).test(fileName);
}

SetFileName = function (name) {

    if (!hasExtension(document.getElementById("btn_Upload").value, ['.jpg', '.gif', '.png', '.jpeg', '.bmp'])) {
        window.parent.ShowAlert("error", "Alert", "File type not supported");
    }
    else {
        var preview = document.querySelector('img');
        var file = document.querySelector('input[type=file]').files[0];
		
        var reader = new FileReader();

        if (file) {
            reader.readAsDataURL(file);
        } else {
            preview.src = "";
        }

        reader.onloadend = function () {
            
            var imageBase64 = reader.result.split(',')[1];
            $.ajax({
                type: 'POST',
                url: 'VIPViewer.aspx/UploadPic',
                async: true,
                data: '{ "imageData" : "' + imageBase64 + '","PdfUploadedImagesPath": "' + document.getElementById('hd_PdfUploadedImagesPath').value + '","CTSCurrentDocumentID": "' + document.getElementById('hd_CTSCurrentDocumentID').value + '" }',
                contentType: 'application/json; charset=utf-8',
                dataType: 'json',
                success: function (data) {
                    var result = data.d;
                    if (result) {
                        document.getElementById("hd_UploadedImageName").value = result;
                        var actionType = document.getElementById('hd_PageActionType').value;
                        switch (actionType) {
                            case 'AddPageAbove':
                                AddPageAbove();
                                break;
                            case 'AddPageUnder':
                                AddPageUnder();
                                break;
                            case 'Replace':
                                Replace();
                                break;
                            default:
                        }
                    }
                    
                },
                error: function (e) {
                    
                }
            });
        }
        ClearUploadFile();
    }
};

ClearUploadFile = function () {
    document.getElementById("hd_UploadedImageName").value = "";
}

//------------------------------------------Thumbnails Sorting

function InitializePagesOrderArray() {
    var pagesCount = PDFViewerApplication.pagesCount;

    if (PagesOrder.length < pagesCount) {
        for (var i = 1; i <= pagesCount; i++) {
            PagesOrder.push(i);
        }
    }
}



//----------------- hta function to take action relative to index page -------------------------- //

function checkIfPageClicked(action) {
    var pageNumber = document.getElementById('pageactionbar').pageNumber;
    if (!pageNumber) {
        ShowAlert('info', 'Alert', 'Please Choose a page');
        return;
    }

    switch (action) {
        case 'AddCorrespondencesUnder':
            AddCorrespondencesUnder();
            break;
        case 'AddFileUnder':
            AddFileUnder();
            break;
        case 'PerformPageAction':
            PerformPageAction('Replace');
            break;
        case 'Delete':
            Delete();
            break;
        case 'Rotate':
            Rotate(true);
            break;
        default:
            break;
    }
    
}