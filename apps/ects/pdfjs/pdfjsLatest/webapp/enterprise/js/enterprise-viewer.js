/**
 * Enterprise PDF Viewer — PDF.js v5.x integration + Annotations.js compatibility layer
 *
 * Globals provided for Annotations.js:
 *   PDFView.pdfViewer.currentScale
 *   PDFViewerApplication.pagesCount / .pdfDocument
 *   AnnotationsArray, AddedPagesDictionary, PageContentDictionary, PagesOrder
 *   eeeeeee, currentTargett, IsFingerprintHidden (viewer.js compat)
 *   closeMenus(), swal() stubs
 *   webViewerInitialized() stub
 *
 * DOM created per page:
 *   <div id="pageContainerN" class="page">
 *     <canvas></canvas>
 *     <div class="textLayer">   ← annotation divs appended here
 *   </div>
 */
(async function () {
    'use strict';

    /* ─── Config from hidden fields injected by EnterpriseViewerServlet ─── */
    var PDF_URL     = document.getElementById('ev_pdfUrl').value;
    var PDFJS_BUILD = document.getElementById('ev_pdfBuild').value;
    var PDFJS_CMAPS = document.getElementById('ev_pdfCmaps').value;
    var PDFJS_FONTS = document.getElementById('ev_pdfFonts').value;
    var _entBaseEl = document.getElementById('ev_entBase');
    window.ENT_BASE = _entBaseEl ? _entBaseEl.value
       // : PDFJS_BUILD.replace(/\/pdfjs\/build\/?$/, '/enterprise');
    : PDFJS_BUILD.replace(/\/apps\/ects\/pdfjs\/pdfjsLatest\/webapp\/pdfjs\/build\/?$/, '/enterprise');
    /* ─── Load PDF.js via dynamic import ─── */
    var pdfjsLib = await import(PDFJS_BUILD + 'pdf.mjs');
    pdfjsLib.GlobalWorkerOptions.workerSrc = PDFJS_BUILD + 'pdf.worker.mjs';

    /* ─── Scale constants (matching old viewer.js lines 95-103) ─── */
    var CSS_UNITS      = 96.0 / 72.0;   // PDF points → CSS pixels at 96 dpi
    var MAX_AUTO_SCALE = 1.25;          // cap for 'auto' mode
    var SCROLLBAR_PADDING = 40;

    /* ─── State ─── */
    var currentScale  = 1.0;
    var pdfDocument   = null;
    var annotReady    = false;
    var pagesReady    = false;
    var _suppressDraw = false;      // prevents double-draw during zoom re-render

    /* ══════════════════════════════════════════════════════
       Compatibility globals expected by Annotations.js
    ══════════════════════════════════════════════════════ */

    window.PDFView = {
        pdfViewer: { get currentScale() { return currentScale; } }
    };

    window.PDFViewerApplication = {
        get pagesCount()  { return pdfDocument ? pdfDocument.numPages : 0; },
        get pdfDocument() { return pdfDocument; },
        /* stubs for closeMenus() in viewer.js */
        annotationbar: { close: function () {} },
        notebar:       { close: function () {} }
    };

    /* Globals set per-click in the textLayer handler (mirrors viewer.js lines 40-41) */
    window.eeeeeee       = null;
    window.currentTargett= null;
    window.IsFingerprintHidden = $('#IsFingerprintHidden').val() || 'false';

    /* viewer.js global variables Annotations.js may read */
    window.saveAnnotCount = 0;

    window.AnnotationsArray      = {};
    window.AddedPagesDictionary  = { pages: [], pagesIndexes: [], pagesById: {} };
    window.PageContentDictionary = {};
    window.PagesOrder            = [];

    /* closeMenus — mirrors viewer.js line 7509 (minus EverSuite-specific bars) */
    window.closeMenus = function () {
        $('div[id^="resizable"]').css('border', '1px solid transparent');
        $('.resizable_menu').css('visibility', 'hidden');
    };

    /* swal stub — used by sendSaveRequestforAnnotations for approve-on-save dialog */
    if (typeof window.swal === 'undefined') {
        window.swal = function (opts, callback) {
            /* Minimal: just call confirm() and forward result to callback */
            if (opts && opts.showCancelButton) {
                var ok = window.confirm((opts.title || '') + '\n' + (opts.text || ''));
                if (typeof callback === 'function') callback(ok);
            } else {
                window.alert((opts && opts.title) ? opts.title : opts);
                if (typeof callback === 'function') callback(true);
            }
        };
        window.swal.close = function () {};
    }

 

   

    /* webViewerInitialized — called from ManuplateAnnotationsData (PDF already loading) */
    window.webViewerInitialized = function () {};

 
    /* window.parent.GetAttachments — called when CSDOC id changes after save.
       In the standalone PNU embedding the parent may not define it; provide a safe no-op. */
    try {
        if (window.parent && typeof window.parent.GetAttachments !== 'function') {
            window.parent.GetAttachments = function () {};
        }
    } catch (e) { /* cross-origin parent — ignore */ }

    /* Wrap SaveDocumentAnnotations so saveAnnotCount is always reset before invocation.
       The original uses saveAnnotCount as a double-click guard but never resets it on
       ajax error, so a failed save would silently break all subsequent save clicks. */
    if (typeof window.SaveDocumentAnnotations === 'function') {
        var _origSaveDocumentAnnotations = window.SaveDocumentAnnotations;
        window.SaveDocumentAnnotations = function () {
            window.saveAnnotCount = 0;
            return _origSaveDocumentAnnotations.apply(this, arguments);
        };
    }

    /**
     * Override getPosition() from Annotations.js.
     * The original walks offsetParent 3 levels and misses the scroll of
     * #ev_viewer_container, causing every annotation after the first to be
     * placed with an increasing downward/leftward offset.
     * getBoundingClientRect() is always viewport-relative — same coordinate
     * space as e.clientX / e.clientY — so the subtraction is always exact.
     */
    window.getPosition = function (element) {
        var rect = element.getBoundingClientRect();
        return { x: rect.left, y: rect.top };
    };

    /**
     * Override CreateDraggable() from Annotations.js.
     *
     * The original never sets `position` on the div. jQuery UI's .draggable()
     * then sets it to `position: relative`, which offsets each annotation from
     * its normal-flow position (i.e., stacked after the previous annotation).
     * Only the first annotation lands correctly; every subsequent one is shifted.
     *
     * Fix: set `position: absolute` before jQuery UI sees the element, so
     * jQuery UI leaves it alone. With position:absolute inside the textLayer
     * (itself position:absolute), left/top are always relative to the textLayer
     * origin — exactly what we want.
     */
    (function () {
        var _origCreateDraggable = window.CreateDraggable;
        window.CreateDraggable = function () {
            var div = _origCreateDraggable.apply(this, arguments);
            if (div) div.style.position = 'absolute';
            return div;
        };
    })();


    

    /* ══════════════════════════════════════════════════════
       Signature stubs (EverSuite-specific — show alert)
    ══════════════════════════════════════════════════════ */
    window.CheckApproveButtonDisplay = function () {
        var ctsUserIsManager = (document.getElementById('cts_user_is_manager') || {}).value || '';
        var isApproveRequired = (document.getElementById('isApproveRequired') || {}).value || '';
        if (isApproveRequired === 'true' && ctsUserIsManager === 'true') {
            var esContext = document.getElementById('ES_CONTEXT').value;
            var attachId  = document.getElementById('attachmentIdHidden').value;
            var folderId  = document.getElementById('folderIdHidden').value;
            var userId    = (document.getElementById('ctsUserId') || {}).value || '';
            $.ajax({
                url: esContext + '/EctsPDFC?C=HasPermissionToApprove'
                    + '&attachmentId=' + encodeURIComponent(attachId)
                    + '&folderId='     + encodeURIComponent(folderId)
                    + '&userId='       + encodeURIComponent(userId),
                type: 'GET',
                success: function (data) {
                    if (data === 'true') {
                        $('#approveButton').show();
                    }
                },
                error: function () {}
            });
        }
    };

    window.ApproveDocument = function () {
        swal({
            title: resources_approveDocumentConfirmTitle,
            showCancelButton: true,
            confirmButtonText: resources_Yes,
            cancelButtonText: resources_No,
            closeOnConfirm: false,
            closeOnCancel: false
        },
        function (isConfirm) {
            if (isConfirm) {
                $(".confirm").attr('disabled', 'disabled');
                $("body").addClass("loading");
                $('.abcmodal').fadeIn(10);
                $('.overlay').fadeIn(10);

                var esContext   = document.getElementById('ES_CONTEXT').value;
                var request = {};
                request.folderId     = document.getElementById('folderIdHidden').value;
                request.transferId   = document.getElementById('transferIdHidden').value;
                request.userId       = $('#ctsUserId').val();
                request.attachmentId = document.getElementById('attachmentIdHidden').value;
                request.itemId       = $('#itemIdHidden').val();
                request.language     = document.getElementById('hd_Language').value;
                request.usercode     = document.getElementById('UserToken').value;

                var isSignatureExist = false;
                for (var i in AnnotationsArray) {
                    for (var j in AnnotationsArray[i]) {
                        if (AnnotationsArray[i][j].SignType && AnnotationsArray[i][j].SignType === 'signature') {
                            isSignatureExist = true;
                            break;
                        }
                    }
                }

                if (isSignatureExist) {
                    $(".confirm").removeAttr("disabled");
                    $("body").removeClass("loading");
                    $('.abcmodal').fadeOut(500);
                    $('.overlay').fadeOut(500);
                    Alert(resources_saveSignatureBeforeApprove);
                    return;
                }

                $.ajax({
                    url: esContext + '/EctsPDFC?C=ApproveDocument',
                    type: 'POST',
                    data: { "data": JSON.stringify(request) },
                    async: false,
                    processData: true,
                    success: function (data) {
                        $("body").removeClass("loading");
                        $('.abcmodal').fadeOut(500);
                        $('.overlay').fadeOut(500);
                        if (data.Status === 'Success') {
                            var documentId      = data.newDocId;
                            var transferId      = data.newTransferId;
                            var documentType    = data.newType;
                            var ReferenceNumber = data.newReferenceNumber;
                            var nodeId          = "50097";

                            $(window.top.document).find("#iframe_container")[0].src =
                                "ShowPageGrid?Template=apps/ects/templates/Grid/Grid.html&UseFM=yes&nodeId=" + nodeId
                                + "&NodeId=" + nodeId
                                + "&newReferenceNumber=" + ReferenceNumber
                                + "&JSADDON=apps/ctsc/scripts/correspondence_Addon.js";
                        } else {
                            swal.close();
                            Swal.fire({
                                title: resources_Alert,
                                text: data.Message,
                                showCloseButton: true,
                                confirmButtonText: new_corr_ok,
                                icon: 'error'
                            });
                        }
                    },
                    error: function () {
                        swal.close();
                        $("body").removeClass("loading");
                        $('.abcmodal').fadeOut(500);
                        $('.overlay').fadeOut(500);
                    }
                });
            } else {
                swal.close();
            }
        });
    };

    /* ShowWaitScreen / HideWaitScreen — used by signature and fingerprint flows */
    window.ShowWaitScreen = function (message) {
        var el = document.getElementById('WaitScreenDiv');
        if (el) { document.getElementById('WaitMessage').textContent = message || ''; el.style.display = 'block'; }
    };
    window.HideWaitScreen = function () {
        var el = document.getElementById('WaitScreenDiv');
        if (el) el.style.display = 'none';
    };

    /* ShowConfirmation — used by fingerprint flow (window.parent.ShowConfirmation) */
    window.ShowConfirmation = function (title, text, okCallback) {
        if (window.confirm(title + '\n' + text)) { if (typeof okCallback === 'function') okCallback(); }
    };

    /* ══════════════════════════════════════════════════════
       FingerprintSdkTest — mirrors viewer.js lines 55-90
    ══════════════════════════════════════════════════════ */
    var FingerprintSdkTest = (function () {
        function FingerprintSdkTest(ev, txt) {
            var _instance = this;
            this.operationToRestart = null;
            this.acquisitionStarted = false;
            this.sdk = new Fingerprint.WebApi;
            this.sdk.onDeviceDisconnected = function () {
                alert('The finger print device is disconnected');
            };
            this.sdk.onCommunicationFailed = function () {
                alert('Could not communicate with the finger print device');
            };
            this.sdk.onSamplesAcquired = function (s) {
                fingerPrintAcquired(s, ev, txt);
            };

            FingerprintSdkTest.prototype.startCapture = function (reader) {
                if (this.acquisitionStarted) return;
                this.operationToRestart = this.startCapture;
                this.sdk.startAcquisition(Fingerprint.SampleFormat.PngImage, reader).then(function () {
                }, function (error) {
                    alert(error.message);
                });
            };

            FingerprintSdkTest.prototype.getInfo = function () {
                return this.sdk.enumerateDevices();
            };
        }
        return FingerprintSdkTest;
    })();

    /* fingerPrintAcquired — mirrors viewer.js lines 7780-7834 */
    function fingerPrintAcquired(s, e, txt) {
        var samples = JSON.parse(s.samples);
        var scannedFinger = Fingerprint.b64UrlTo64(samples[0]);

        var data = {
            fingerPrint: scannedFinger,
            token: document.getElementById('UserToken').value
        };

        $.ajax({
            type: 'POST',
            url: 'CTSC?C=validatefingerprint',
            data: data,
            dataType: 'json',
            success: function (retVal) {
                if (retVal.d === true) {
                    HideWaitScreen();
                    if (typeof window.parent.ShowAlert === 'function') {
                        window.parent.ShowAlert('error', resources_Ok, resources_FingerPrintValid);
                    }
                    try {
                        $('div[id^="resizable"]').css('border', '1px solid transparent');
                        $('.resizable_menu').css('visibility', 'hidden');
                        if (document.getElementById('hd_AnnotationIndex').value > -1) {
                            var pageNum = $(txt).parent().attr('id').split('pageContainer')[1];
                            var newAnnotation = AddAnnotationObject(e, pageNum, txt, AnnotationsArray);
                            if (newAnnotation != null) {
                                DrawAnnotationObject(newAnnotation, $(txt));
                            }
                        }
                    } catch (ex) { console.error('fingerPrintAcquired error:', ex); }
                } else {
                    HideWaitScreen();
                    if (typeof window.parent.ShowAlert === 'function') {
                        window.parent.ShowAlert('error', resources_Warning, resources_FingerPrintNotValid);
                    }
                }
            },
            error: function () {
                HideWaitScreen();
                if (typeof window.parent.ShowAlert === 'function') {
                    window.parent.ShowAlert('error', resources_Warning, resources_ErrorHasOccured);
                }
            }
        });
    }

    /* ══════════════════════════════════════════════════════
       Page rendering
    ══════════════════════════════════════════════════════ */

    /**
     * Attach click handler to a textLayer div so users can place annotations.
     * Mirrors the textLayerDiv.addEventListener("click",...) in viewer.js lines 3764-3910.
     */
    function attachTextLayerClickHandler(textLayerDiv, pageNum) {
        textLayerDiv.addEventListener('click', function (e) {
            /* Always hide annotation context menus on any page click — mirrors viewer.js line 3765 */
            $('div[id^="resizable"]').css('border', '1px solid transparent');
            $('.resizable_menu').css('visibility', 'hidden');
            closeMenus();

            var annotationIndex = parseInt(document.getElementById('hd_AnnotationIndex').value, 10);
            if (isNaN(annotationIndex) || annotationIndex < 0) return;

            window.eeeeeee        = e;
            window.currentTargett = textLayerDiv;   /* e.currentTarget — same as viewer.js line 3767 */
            var signatureDisablePinRequest = document.getElementById('hd_SignatureDisablePinRequest').value;

            /* ── Signature annotation (type 7) — mirrors viewer.js lines 3771-3871 ── */
            if (annotationIndex === 7) {

                /* Branch 1: Fingerprint authentication */
                if (IsFingerprintHidden === 'true') {
                    var reader;
                    var fingerPrint = new FingerprintSdkTest(e, textLayerDiv);
                    var allReaders = fingerPrint.getInfo();
                    allReaders.then(function (sucessObj) {
                        reader = sucessObj[0];
                    }, function (error) {
                        alert(error.message);
                    });
                    window.ShowConfirmation(resources_FingerPrint, resources_FingerPrintConfirmation, function () {
                        if (typeof swal !== 'undefined' && swal.close) swal.close();
                        ShowWaitScreen(resources_ScanFingerPrint);
                        fingerPrint.startCapture(reader);
                    });
                }

                /* Branch 2: PIN disabled — add signature directly */
            /*    else if (signatureDisablePinRequest === 'true') {
                    try {
                        var newAnnotation = AddAnnotationObject(e, pageNum, textLayerDiv, AnnotationsArray);
                        if (newAnnotation != null) {
                            DrawAnnotationObject(newAnnotation, $(textLayerDiv));
                        }
                        document.body.classList.remove('annot-mode');
                    } catch (ex) {
                        console.error('Annotation add error:', ex);
                    }
                }*/

                /* Branch 3: PIN required — prompt and verify */
                else {
	debugger;
                    messagePrompt(resources_EnterPinCode, '', resources_EnterPinCode, function (inputValue) {
                        if (inputValue === false) {
                            if (typeof HideMask === 'function') HideMask();
                        } else {
                            if (inputValue !== '') {
                                var signatureId = document.getElementById('hd_SignatureId').value;
                                var data = {
                                    Token: $('#hd_ContactId').val(),
                                    signId: signatureId,
                                    pin: inputValue
                                };
                                $.ajax({
                                    url: 'EctsPDFC?C=checksignaturepassword',
                                    data: data,
                                    type: 'POST',
                                    success: function (data) {
                                        if (data.result) {
                                            try {
                                                $('div[id^="resizable"]').css('border', '1px solid transparent');
                                                $('.resizable_menu').css('visibility', 'hidden');
                                                if (document.getElementById('hd_AnnotationIndex').value > -1) {
                                                    var newAnnotation = AddAnnotationObject(e, pageNum, textLayerDiv, AnnotationsArray);
                                                    if (newAnnotation != null) {
                                                        DrawAnnotationObject(newAnnotation, $(textLayerDiv));
                                                    }
                                                }
                                                document.body.classList.remove('annot-mode');
                                            } catch (ex) { console.error('Signature add error:', ex); }
                                        } else {
                                            Alert(resources_InvalidPinCode);
                                            document.getElementById('hd_AnnotationIndex').value = -1;
                                            document.getElementById('hd_SignaturePin').value = '';
                                        }
                                    },
                                    error: function () {
                                        Alert('Error');
                                    }
                                });
                            } else {
                                Alert(resources_EnterPinCodeFirst);
                                document.getElementById('hd_AnnotationIndex').value = -1;
                                document.getElementById('hd_SignaturePin').value = '';
                            }
                        }
                    }, function () {
                        /* cancel */
                        document.getElementById('hd_AnnotationIndex').value = -1;
                        document.getElementById('hd_SignaturePin').value = '';
                    }, 'password');
                }
                return; /* signature handled — skip generic path */
            }

            /* ── Generic annotation flow (non-signature types) ── */
            try {
                /* annotationIndex==27 (handwriting): only one canvas per page */
                if (annotationIndex === 27) {
                    if ($('#handwritingMainDiv' + pageNum).length > 0) {
                        alert('Already opened on this page.');
                        document.getElementById('hd_AnnotationIndex').value = -1;
                        return;
                    }
                }

                var newAnnotation = AddAnnotationObject(e, pageNum, textLayerDiv, AnnotationsArray);
                /* NOTE: AddAnnotationObject already pushes to AnnotationsArray and resets
                   hd_AnnotationIndex — do NOT duplicate those here. */
                if (newAnnotation != null) {
                    DrawAnnotationObject(newAnnotation, $(textLayerDiv));
                }
                /* Remove crosshair cursor; user must re-click toolbar for next annotation */
                document.body.classList.remove('annot-mode');
            } catch (ex) {
                console.error('Annotation add error:', ex);
            }
        }, true /* useCapture — same as viewer.js */);
    }

    async function renderPage(num) {
        var page = await pdfDocument.getPage(num);
        var vp   = page.getViewport({ scale: currentScale * CSS_UNITS });
        var W    = Math.floor(vp.width);
        var H    = Math.floor(vp.height);

        var viewer  = document.getElementById('viewer');
        var pageDiv = document.getElementById('pageContainer' + num);
        var isNew   = !pageDiv;

        if (isNew) {
            pageDiv = document.createElement('div');
            pageDiv.id        = 'pageContainer' + num;
            pageDiv.className = 'page';
            viewer.appendChild(pageDiv);

            window.PageContentDictionary[num] = {
                IsOriginal: true, IsDeleted: false, IsReplaced: false,
                IsRotated: false, RotationDegrees: 0
            };
            window.PagesOrder.push(num);
        }

        pageDiv.style.cssText =
            'position:relative; width:' + W + 'px; height:' + H + 'px;' +
            'margin:0 auto 12px; background:#fff;' +
            'box-shadow:0 4px 12px rgba(0,0,0,0.4); display:block;';

        /* Canvas */
        var canvas = pageDiv.querySelector('canvas');
        if (!canvas) {
            canvas = document.createElement('canvas');
            canvas.style.display = 'block';
            pageDiv.insertBefore(canvas, pageDiv.firstChild);
        }
        canvas.width  = W;
        canvas.height = H;
        /* Hide until render completes — PDF.js paints progressively (text first,
           images second), which made image-heavy pages flash incomplete content
           for ~1s. Visibility keeps the layout box so scroll doesn't jump. */
        canvas.style.cssText = 'display:block; visibility:hidden;';

        /* TextLayer — annotation overlay (must be on top of canvas) */
        var textLayer = pageDiv.querySelector('.textLayer');
        if (!textLayer) {
            textLayer = document.createElement('div');
            textLayer.className = 'textLayer';
            pageDiv.appendChild(textLayer);
            /* Attach click handler only once */
            attachTextLayerClickHandler(textLayer, num);
        }
        textLayer.style.cssText =
            'position:absolute; top:0; left:0;' +
            'width:' + W + 'px; height:' + H + 'px;' +
            'overflow:visible; pointer-events:auto;';

        await page.render({ canvasContext: canvas.getContext('2d'), viewport: vp }).promise;
        canvas.style.visibility = 'visible';
        return pageDiv;
    }

    async function renderAllPages(clearFirst) {
        var viewer = document.getElementById('viewer');
        if (clearFirst) {
            viewer.innerHTML         = '';
            window.PageContentDictionary = {};
            window.PagesOrder            = [];
        }

        /* ── Compute 'auto' scale from first page (matches old viewer.js:4877-4883) ──
           NOTE: baseVp from getViewport({scale:1}) is in PDF points (1pt = 1 CSS px @ 72dpi),
           but renderPage() uses scale*CSS_UNITS, so the divisor must include CSS_UNITS too,
           otherwise the rendered page is ~1.33x wider than the container (causes h-scroll). */
        var firstPage  = await pdfDocument.getPage(1);
        var baseVp     = firstPage.getViewport({ scale: 1.0 });
        var cont       = document.getElementById('ev_viewer_container');
        var basePxW           = baseVp.width  * CSS_UNITS;
        var basePxH           = baseVp.height * CSS_UNITS;
        var isLandscape       = baseVp.width > baseVp.height;
        var pageWidthScale    = (cont.clientWidth  - SCROLLBAR_PADDING) / basePxW;
        var pageHeightScale   = (cont.clientHeight - SCROLLBAR_PADDING) / basePxH;
        var horizontalScale   = isLandscape ? Math.min(pageHeightScale, pageWidthScale) : pageWidthScale;
        currentScale          = Math.min(MAX_AUTO_SCALE, horizontalScale);

        for (var i = 1; i <= pdfDocument.numPages; i++) {
            await renderPage(i);
        }

        /* Update toolbar page counter */
        var numEl  = document.getElementById('ev_numPages');
        var pageEl = document.getElementById('pageNumber');
        if (numEl)  numEl.textContent = '/ ' + pdfDocument.numPages;
        if (pageEl) { pageEl.value = 1; pageEl.max = pdfDocument.numPages; }

        pagesReady = true;
        console.log('scaleValue: ' + PDFView.pdfViewer.currentScale);
        if (!_suppressDraw) checkAndDraw();

        setupIntersectionObserver();
    }

    /* ══════════════════════════════════════════════════════
       Annotation drawing
    ══════════════════════════════════════════════════════ */

    function checkAndDraw() {
        if (!annotReady || !pagesReady || _suppressDraw) return;
        for (var i = 1; i <= pdfDocument.numPages; i++) {
            var key    = "'" + i + "'";
            var annots = window.AnnotationsArray[key];
            if (annots && annots.length) {
                var pageDiv = document.getElementById('pageContainer' + i);
                if (pageDiv) {
                    var tl = pageDiv.querySelector('.textLayer');
                    if (tl) DrawAnnotations($(annots), $(tl));
                }
            }
        }
    }

    /* ══════════════════════════════════════════════════════
       Annotation loading from EverSuite backend
    ══════════════════════════════════════════════════════ */

    function loadAnnotations() {
        return new Promise(function (resolve) {
            var esContext  = document.getElementById('ES_CONTEXT').value;
            var itemId     = document.getElementById('itemIdHidden').value;
            var attachId   = document.getElementById('attachmentIdHidden').value;
            var folderId   = document.getElementById('folderIdHidden').value;
            var transferId = document.getElementById('transferIdHidden').value;
            var lang       = document.getElementById('hd_Language').value;
            var deptId     = (document.getElementById('ctsDepartmentID') || {}).value || '';
            var userId     = (document.getElementById('ctsUserId') || {}).value || '';
debugger;
          /*  if (!itemId || !attachId || !esContext) {
                 No document context — annotations disabled, fall back to ev_pdfUrl 
                annotReady = true;
                resolve(PDF_URL);
                return;
            }*/

            var docMode = (document.getElementById('documentModeHidden') || {}).value || '';
            var comingFrom = (document.getElementById('comingFromHidden') || {}).value || '';
            var nodeId  = (document.getElementById('hd_nodeId') || {}).value || '';
            var migrated = (document.getElementById('migratedHidden') || {}).value || '';

            var url = esContext + '/EctsPDFC?C=GetAnnotations'
                + '&ctsAttachmentId=' + encodeURIComponent(attachId)
                + '&csDocId='         + encodeURIComponent(itemId)
                + '&documentId='      + encodeURIComponent(folderId)
                + '&transferId='      + encodeURIComponent(transferId)
                + '&documentMode='    + encodeURIComponent(docMode)
                + '&comingFrom='      + encodeURIComponent(comingFrom)
                + '&language='        + encodeURIComponent(lang)
                + '&ctsDepartmentID=' + encodeURIComponent(deptId)
                + '&ctsUserId='       + encodeURIComponent(userId)
                + '&nodeId='          + encodeURIComponent(nodeId)
                + '&migrated='        + encodeURIComponent(migrated);

            $.ajax({
                url: url, cache: false,
                success: function (data) {
	
	 							if(data=="" || $('#view_attachment').val() != 'true'){
										if(data==""){
											if (lang == 'ar' || lang == 'AR'){ 
												Alert("\u062a\u0639\u0630\u0631\u0020\u062a\u062d\u0645\u064a\u0644\u0020\u0627\u0644\u0645\u0631\u0641\u0642");
												}else
												Alert("The attachment failed to download.");
											}else
		                      	    	  Alert(resources_noPermissionOnAttachment);
		                      	    	  $("body").removeClass("loading");
		                                  $('.abcmodal').fadeOut(500);
		                                  $('.overlay').fadeOut(500);
		                      	    	  return;
		                      	      }  
	
	
	
                    var pdfUrlFromServer = null;
                    try {
                        var outer  = (typeof data === 'string') ? JSON.parse(data) : data;
                        var parsed = JSON.parse(outer.dataa);

                        /* Ported from VIPViewer.html line 912: non-DMSC launches whose
                           server-resolved DKEY differs from the inbound itemId must be
                           re-opened against the correct document via the parent frame.
                           window.top.pathname access can throw on cross-origin embeds,
                           so guard it. */
                        try {
                            var topPathname = window.top.location.pathname;
                            if (!topPathname.includes('/DMSC')) {
                                if (itemId != parsed.DKEY && (migrated == '' || migrated == '0')) {
                                    var isApproveReq = (document.getElementById('isApproveRequired') || {}).value || '';
                                    if (window.parent && typeof window.parent.openViewer === 'function') {
                                        window.parent.openViewer(parsed.DKEY, attachId, isApproveReq);
                                    }
                                    annotReady = true;
                                    resolve(PDF_URL);
                                    return;
                                }
                            }
                        } catch (e) { /* cross-origin top — skip redirect */ }

                        /* Update document metadata */
                        var dkey = parsed.DKEY || itemId;
                        document.getElementById('itemId').value = dkey;
                        $('#itemIdHidden').val(dkey);
                        if (parsed.url) {
                            $('#hd_PdfFilePath').val(parsed.url);
                            pdfUrlFromServer = parsed.url;
                        }
                        /* Set metadata from response (matches VIPViewer ManuplateAnnotationsData) */
                        if (parsed.creator != null) {
                            $('#attachment_owner').val(parsed.creator);
                        }
                        if (parsed.tmpUrl != null) {
                            $('#hd_PdfFileTempPath').val(parsed.tmpUrl);
                        }
                        if (parsed.CanUserEditPDF != null) {
                            $('#hd_CanEditPdfDocument').val(parsed.CanUserEditPDF);
                        }
                        if (parsed.folderTag != null) {
                            $('#folderTagHidden').val(parsed.folderTag);
                        }
                        if (parsed.parentTransferId != null) {
                            $('#parentTransferIdHidden').val(parsed.parentTransferId);
                        }

                        /* Parse annotation data */
                        if (parsed.Annotations) {
                            window.AnnotationsArray = JSON.parse(JSON.parse(parsed.Annotations));
                        }

                        /* ── Ported from VIPViewer ManuplateAnnotationsData ── */

                        /* Remove edit controls when user has no edit permission */
                        if (parsed.CanUserEditPDF == false || parsed.CanUserEditPDF === 'false') {
                            $('.hidediv').remove();
                        }

                        /* Show "Download Signed Document" when server says the signed copy exists */
                        var downloadStcSign = ($('#download_stc_sign').val() || '');
                        debugger;
	
					if (parsed.showprintstcsign == true && (downloadStcSign == true || downloadStcSign === 'true')) {

                            $('#printsigneddocument').show();
                        }

                        /* Show "Print without watermark" only for documents with privacy > 2 */
                        if (parsed.documentPrivacy != null) {
                            $('#documentPrivacy').val(parsed.documentPrivacy);
                            if (parsed.documentPrivacy > 2) {
                                var withoutWatermark = ($('#cts_without_print_watermark').val() || '');
                                if (withoutWatermark === 'true' || withoutWatermark === '1') {
                                    $('#printwithoutbarandwatermark').show();
                                }
                            }
                        }

                        /* Default barcode: scan page-1 annotations for type 11 and set hd_BarcodeImageName */
                        var page1Annots = window.AnnotationsArray["'1'"];
                        if (page1Annots) {
                            var barcodeAnnot = null;
                            for (var bi = 0; bi < page1Annots.length; bi++) {
                                if (page1Annots[bi] && (page1Annots[bi].Type == '11' || page1Annots[bi].Type == 11)) {
                                    barcodeAnnot = page1Annots[bi];
                                    break;
                                }
                            }
                            if (barcodeAnnot) {
                                document.getElementById('hd_BarcodeImageName').value = barcodeAnnot.iPadImageName;
                            }
                        }

                    } catch (ex) {
                        console.warn('Annotation parse error:', ex);
                    }
                    annotReady = true;
                    CheckApproveButtonDisplay();
                    resolve(pdfUrlFromServer || PDF_URL);
                },
                error: function () {
                    annotReady = true;  /* treat errors as empty annotations */
                    resolve(PDF_URL);
                }
            });
        });
    }

    /* ══════════════════════════════════════════════════════
       Zoom + re-render
    ══════════════════════════════════════════════════════ */

    async function rerender() {
        _suppressDraw = true;

        /* Remove existing annotation divs (they'll be redrawn at new scale) */
        $('div[id^="resizable"]').remove();
        $('div[id^="draggable"]').remove();
        $('[id^="annotationNote_"]').remove();
        $('[id^="handwritingMainDiv"]').remove();

        await renderAllPages(false);   /* re-render canvases in-place */

        _suppressDraw = false;

        /* Redraw all annotations at new scale */
        for (var i = 1; i <= pdfDocument.numPages; i++) {
            var key    = "'" + i + "'";
            var annots = window.AnnotationsArray[key];
            if (annots && annots.length) {
                var pageDiv = document.getElementById('pageContainer' + i);
                if (pageDiv) {
                    var tl = pageDiv.querySelector('.textLayer');
                    if (tl) DrawAnnotations($(annots), $(tl));
                }
            }
        }
    }

    window.evZoom = async function (delta) {
        currentScale = Math.max(0.25, Math.min(5.0, currentScale + delta));
        var zEl = document.getElementById('ev_zoom');
        if (zEl) zEl.textContent = Math.round(currentScale * 100) + '%';
        await rerender();
    };

    window.evFitWidth = async function () {
        var page = await pdfDocument.getPage(1);
        var vp   = page.getViewport({ scale: 1.0 });
        var cont = document.getElementById('ev_viewer_container');
        /* divisor must include CSS_UNITS — see note in renderAllPages() auto-scale calc */
        currentScale = (cont.clientWidth - 40) / (vp.width * CSS_UNITS);
        var zEl = document.getElementById('ev_zoom');
        if (zEl) zEl.textContent = Math.round(currentScale * 100) + '%';
        await rerender();
    };

    /* ══════════════════════════════════════════════════════
       Page navigation
    ══════════════════════════════════════════════════════ */

    window.evGoPage = function (n) {
        var el = document.getElementById('pageContainer' + n);
        if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
        var pageEl = document.getElementById('pageNumber');
        if (pageEl) pageEl.value = n;
    };

    function setupPageNav() {
        var prevBtn = document.getElementById('previous');
        var nextBtn = document.getElementById('next');
        var pageEl  = document.getElementById('pageNumber');
        if (prevBtn) prevBtn.addEventListener('click', function () {
            var n = parseInt(pageEl.value) || 1;
            if (n > 1) evGoPage(n - 1);
        });
        if (nextBtn) nextBtn.addEventListener('click', function () {
            var n = parseInt(pageEl.value) || 1;
            if (n < pdfDocument.numPages) evGoPage(n + 1);
        });
        if (pageEl) pageEl.addEventListener('change', function () {
            var n = parseInt(this.value);
            if (n >= 1 && n <= pdfDocument.numPages) evGoPage(n);
        });
    }

    /* ══════════════════════════════════════════════════════
       IntersectionObserver — track visible page
    ══════════════════════════════════════════════════════ */

    function setupIntersectionObserver() {
        var container = document.getElementById('ev_viewer_container');
        if (!container || !window.IntersectionObserver) return;
        var io = new IntersectionObserver(function (entries) {
            entries.forEach(function (e) {
                if (e.isIntersecting) {
                    var n = parseInt(e.target.id.replace('pageContainer', ''), 10);
                    if (!isNaN(n)) {
                        var pageEl = document.getElementById('pageNumber');
                        if (pageEl) pageEl.value = n;
                        /* sync thumbnail selected state */
                        document.querySelectorAll('#thumbnailView .thumbnail').forEach(function (el) {
                            el.classList.remove('selected');
                        });
                        var tc = document.getElementById('thumbnailContainer' + n);
                        if (tc) {
                            tc.classList.add('selected');
                            tc.scrollIntoView({ block: 'nearest' });
                        }
                    }
                }
            });
        }, { root: container, threshold: 0.3 });
        document.querySelectorAll('.page').forEach(function (el) { io.observe(el); });
    }

    /* ══════════════════════════════════════════════════════
       Sidebar toggles
    ══════════════════════════════════════════════════════ */

    /* Lazy-load guard flags (set to 1 by custom.js after first successful load) */
    window.getUserSignaturesDone     = 0;
    window.getAttachofcurrentCorrDone = 0;
    window.getVersionsofAttachDone   = 0;

    function setupSidebars() {
        var outerContainer = document.getElementById('outerContainer');
        if (!outerContainer) return;

        /* sidebarToggle — page thumbnails */
        document.getElementById('sidebarToggle').addEventListener('click', function () {
            closeMenus();
            if ($('#outerContainer').hasClass('sidebarOpen2')) { document.getElementById('sidebarToggle2').click(); }
            if ($('#outerContainer').hasClass('sidebarOpen3')) { document.getElementById('sidebarToggle3').click(); }
            if ($('#outerContainer').hasClass('sidebarOpen4')) { document.getElementById('sidebarToggle4').click(); }
            this.classList.toggle('toggled');
            outerContainer.classList.add('sidebarMoving');
            outerContainer.classList.toggle('sidebarOpen');
        });

        /* sidebarToggle2 — signatures (hidden in viewMode/versionViewMode) */
if($("#viewModeHidden").val()!="true" && $("#versionViewModeHidden").val()!="true" && document.getElementById('sidebarToggle2')!=null){

            document.getElementById('sidebarToggle2').addEventListener('click', function () {
                closeMenus();
                if ($('#outerContainer').hasClass('sidebarOpen'))  { document.getElementById('sidebarToggle').click(); }
                if ($('#outerContainer').hasClass('sidebarOpen3')) { document.getElementById('sidebarToggle3').click(); }
                if ($('#outerContainer').hasClass('sidebarOpen4')) { document.getElementById('sidebarToggle4').click(); }
                if (!outerContainer.classList.contains('sidebarOpen2')) {
                    if (getUserSignaturesDone == 0) getUserSignatures();
                }
                this.classList.toggle('toggled');
                outerContainer.classList.add('sidebarMoving2');
                outerContainer.classList.toggle('sidebarOpen2');
            });
        }

        /* sidebarToggle3 — attachments
           Migrated documents have no attachment sidebar (button is hidden in HTML),
           so skip wiring the listener. Mirrors viewer.js:7099 in the old viewer. */
        if ($('#migratedHidden').val() != '1' && document.getElementById('sidebarToggle3')) {
        document.getElementById('sidebarToggle3').addEventListener('click', function () {
            closeMenus();
            if ($('#outerContainer').hasClass('sidebarOpen'))  { document.getElementById('sidebarToggle').click(); }
            if ($('#outerContainer').hasClass('sidebarOpen2')) { document.getElementById('sidebarToggle2').click(); }
            if ($('#outerContainer').hasClass('sidebarOpen4')) { document.getElementById('sidebarToggle4').click(); }
            if (!outerContainer.classList.contains('sidebarOpen3')) {
                if (getAttachofcurrentCorrDone == 0) getAttachmentsofcurrentCorrespondence();
            }
            this.classList.toggle('toggled');
            outerContainer.classList.add('sidebarMoving3');
            outerContainer.classList.toggle('sidebarOpen3');
        });
        }

        /* sidebarToggle4 — versions (only if permission) */
       // if ($('#cts_can_see_versions').val() == 'true' || $('#cts_can_see_versions').val() == '1') {
            document.getElementById('sidebarToggle4').addEventListener('click', function () {
                closeMenus();
                if ($('#outerContainer').hasClass('sidebarOpen'))  { document.getElementById('sidebarToggle').click(); }
                if ($('#outerContainer').hasClass('sidebarOpen2')) { document.getElementById('sidebarToggle2').click(); }
                if ($('#outerContainer').hasClass('sidebarOpen3')) { document.getElementById('sidebarToggle3').click(); }
                if (!outerContainer.classList.contains('sidebarOpen4')) {
                    if (getVersionsofAttachDone == 0) getVersionsofcurrentAtatch();
                }
                this.classList.toggle('toggled');
                outerContainer.classList.add('sidebarMoving4');
                outerContainer.classList.toggle('sidebarOpen4');
            });
       // }
    }

    /* ══════════════════════════════════════════════════════
       Thumbnail sidebar
    ══════════════════════════════════════════════════════ */

    async function buildThumbnails() {
        var thumbView = document.getElementById('thumbnailView');
        if (!thumbView) return;
        thumbView.innerHTML = '';

        var THUMB_WIDTH = 98; // matches old viewer ThumbnailView.canvasWidth

        for (var i = 1; i <= pdfDocument.numPages; i++) {
            var page    = await pdfDocument.getPage(i);
            var baseVp  = page.getViewport({ scale: 1.0 });
            var ratio   = baseVp.height / baseVp.width;
            var tScale  = THUMB_WIDTH / baseVp.width;
            var tHeight = Math.floor(THUMB_WIDTH * ratio);
            var tVp     = page.getViewport({ scale: tScale });

            /* Canvas — id="thumbnail{N}" class="thumbnailImage" (matches old viewer) */
            var canvas = document.createElement('canvas');
            canvas.id        = 'thumbnail' + i;
            canvas.className = 'thumbnailImage';
            canvas.width     = THUMB_WIDTH;
            canvas.height    = tHeight;
            var ctx = canvas.getContext('2d');
            ctx.fillStyle = '#fff';
            ctx.fillRect(0, 0, THUMB_WIDTH, tHeight);
            await page.render({ canvasContext: ctx, viewport: tVp }).promise;

            /* thumbnailSelectionRing (matches old viewer) */
            var ring = document.createElement('div');
            ring.className   = 'thumbnailSelectionRing';
            ring.style.width  = THUMB_WIDTH + 'px';
            ring.style.height = tHeight    + 'px';
            ring.appendChild(canvas);

            /* thumbnailContainer{N} div (matches old viewer) */
            var div = document.createElement('div');
            div.id        = 'thumbnailContainer' + i;
            div.className = 'thumbnail' + (i === 1 ? ' selected' : '');
            div.setAttribute('data-page', i);
            div.appendChild(ring);

            /* anchor wrapper — pageno attr matches old viewer */
            var anchor = document.createElement('a');
            anchor.href = '#page=' + i;
            anchor.setAttribute('pageno', i);
            anchor.style.cssText = 'display:block; text-decoration:none;';
            anchor.appendChild(div);

            (function (pageNum) {
                anchor.addEventListener('click', function (e) {
                    e.preventDefault();
                    evGoPage(pageNum);
                    thumbView.querySelectorAll('.thumbnail').forEach(function (el) {
                        el.classList.remove('selected');
                    });
                    document.getElementById('thumbnailContainer' + pageNum).classList.add('selected');
                });
            })(i);

            thumbView.appendChild(anchor);
        }
    }

  
    /* ══════════════════════════════════════════════════════
       Bootstrap — load PDF and initialise viewer
    ══════════════════════════════════════════════════════ */

    document.getElementById('ev_loading').style.display = 'flex';


 try {
        var parentUrl = window.parent.location.href;
        if (parentUrl.includes('GetDMSRecords')) {
            $('#printoriginal').hide();
            $('#printsigneddocument').hide();
            $('#printwithoutbarandwatermark').hide();
        } else {
            /* printsigneddocument stays hidden by default; shown only by ManuplateAnnotationsData logic */
            $('#printsigneddocument').hide();
            $('#printwithoutbarandwatermark').hide();
        }
    } catch (e) { /* cross-origin parent — skip */ }

    /* Step 1: fetch annotations + PDF path from EverSuite backend first */
    var resolvedPdfUrl = await loadAnnotations();

    /* Step 2: load PDF using the URL returned by GetAnnotations */
    try {
        pdfDocument = await pdfjsLib.getDocument({
            url:                 resolvedPdfUrl,
            cMapUrl:             PDFJS_CMAPS,
            cMapPacked:          true,
            standardFontDataUrl: PDFJS_FONTS,
            rangeChunkSize:      65536
        }).promise;
    } catch (err) {
        document.getElementById('ev_loading').style.display = 'none';
        var errBox = document.getElementById('ev_error');
        if (errBox) {
            errBox.textContent = 'Failed to load PDF: ' + err.message;
            errBox.style.display = 'block';
        }
        return;
    }

    /* Update PDFViewerApplication.pdfDocument reference (after pdfDocument is set) */
    window.PDFViewerApplication = {
        get pagesCount()  { return pdfDocument ? pdfDocument.numPages : 0; },
        get pdfDocument() { return pdfDocument; },
        annotationbar: { close: function () {} },
        notebar:       { close: function () {} }
    };

    document.getElementById('ev_loading').style.display = 'none';

    setupPageNav();
    setupSidebars();

    /* Set SVG icons on toolbar elements (matches VIPViewer.html:1029) */
    if (typeof SetSVGIcons === 'function') {
        SetSVGIcons();
    }

    /* GetDMSRecords URL check — hide print buttons when opened from DMS records grid */
   



    /* Initialise Select2 dropdowns for user-permission modal (VIPViewer.html:839) */
    if (typeof FillInternal === 'function') {
        FillInternal();
    }

    /* Auto-open sidebar if requested via URL params (matches VIPViewer.html:1171-1181) */
    if ($('#laodAttachmentSideBar').val() == 'true' && $(document).width() > 500) {
        document.getElementById('sidebarToggle3').click();
    }
    if ($('#loadPagesSideBar').val() == 'true' && $(document).width() > 500) {
        document.getElementById('sidebarToggle').click();
    }
    if ($('#loadVersionsSideBar').val() == 'true' && $(document).width() > 500) {
        document.getElementById('sidebarToggle4').click();
    }

    /* Step 3: render pages; checkAndDraw() inside renderAllPages will paint
       annotations since annotReady was already set true by loadAnnotations() */
    await renderAllPages(true);

    /* Build thumbnails in background (non-blocking). After thumbnails exist,
       attach the right-click context menu (makecontextMenuonPages from
       Annotations.js — same as old VIPViewer viewer.js:4037-4040:
         if(attachmentOwner == UserToken && readOnlyyy == "false")
             makecontextMenuonPages(); */
    buildThumbnails().then(function () {
        var readOnly        = $('#hd_Readonly').val();
        var attachmentOwner = $('#attachment_owner').val();
        var userToken       = $('#UserToken').val();
        if (attachmentOwner == userToken && readOnly !== 'true' &&
            typeof makecontextMenuonPages === 'function') {
            try { makecontextMenuonPages(); }
            catch (e) { console.warn('makecontextMenuonPages error:', e); }
        }
    }).catch(function (e) { console.warn('Thumbnail error:', e); });

})();

/* ── User-permission dialog (ported from VIPViewer.html) ──────────────
   Called from Annotations.js when the user clicks the permission icon
   on an annotation.  Reads hidden-field state set by Annotations.js,
   pre-selects the correct radio option, and opens the modal.
   ──────────────────────────────────────────────────────────────────── */
function editUserPermissions() {

    var hd_HideAnnotPermissionSelected = $("#hd_HideAnnotPermissionSelected").val();
    var hd_HideAnnotPermittedusers      = $("#hd_HideAnnotPermittedusers").val();
    var hd_HideAnnotPermitteddepts      = $("#hd_HideAnnotPermitteddepts").val();
    var hd_HideAnnotPermittedusersArray = $("#hd_HideAnnotPermittedusersArray").val();
    var hd_HideAnnotPermitteddeptsArray = $("#hd_HideAnnotPermitteddeptsArray").val();

    /* Reset previous tick / highlight on all three options */
    $("#pagePermissionEveryone, #pagePermissionEveryoneExcept, #pagePermissionNooneExcept")
        .find("#tickSignn").remove();
    $("#pagePermissionEveryone, #pagePermissionEveryoneExcept, #pagePermissionNooneExcept")
        .css("background-color", "");
    $("#pagePermissionEveryoneSpan, #pagePermissionEveryoneExceptSpan, #pagePermissionNooneExceptSpan")
        .addClass('paddingRightSpan');

    if (hd_HideAnnotPermissionSelected == "all" || hd_HideAnnotPermissionSelected == "") {

        $("#pagePermissionEveryone")
            .prepend('<i id="tickSignn" class="fa fa-check green_color"></i>');
        $("#pagePermissionEveryone").css("background-color", " rgba(231, 249, 226, 1)");
        $("#pagePermissionEveryoneSpan").removeClass('paddingRightSpan');

    } else if (hd_HideAnnotPermissionSelected == "pagePermissionEveryoneExcept") {

        if (hd_HideAnnotPermittedusers != "" && hd_HideAnnotPermittedusers != "all") {
            if (hd_HideAnnotPermittedusersArray != "") {
                $('#PermissionsForUserSelect').append(hd_HideAnnotPermittedusersArray);
                $('#PermissionsForUserSelect').trigger('change.select2');
            }
        }

        if (hd_HideAnnotPermitteddepts != "" && hd_HideAnnotPermitteddepts != "all") {
            if (hd_HideAnnotPermitteddeptsArray != "") {
                $('#PermissionsForDeptSelect').append(hd_HideAnnotPermitteddeptsArray);
                $('#PermissionsForDeptSelect').trigger('change.select2');
            }
        }

        $("#pagePermissionEveryoneExcept")
            .prepend('<i id="tickSignn" class="fa fa-check green_color"></i>');
        $("#pagePermissionEveryoneExcept").css("background-color", " rgba(231, 249, 226, 1)");
        $("#pagePermissionEveryoneExceptSpan").removeClass('paddingRightSpan');

    } else if (hd_HideAnnotPermissionSelected == "pagePermissionNooneExcept") {

        if (hd_HideAnnotPermittedusers != "" && hd_HideAnnotPermittedusers != "all") {
            if (hd_HideAnnotPermittedusersArray != "") {
                $('#PermissionsForUserSelect').append(hd_HideAnnotPermittedusersArray);
                $('#PermissionsForUserSelect').trigger('change.select2');
            }
        }

        if (hd_HideAnnotPermitteddepts != "" && hd_HideAnnotPermitteddepts != "all") {
            if (hd_HideAnnotPermitteddeptsArray != "") {
                $('#PermissionsForDeptSelect').append(hd_HideAnnotPermitteddeptsArray);
                $('#PermissionsForDeptSelect').trigger('change.select2');
            }
        }

        $("#pagePermissionNooneExcept")
            .prepend('<i id="tickSignn" class="fa fa-check green_color"></i>');
        $("#pagePermissionNooneExcept").css("background-color", " rgba(231, 249, 226, 1)");
        $("#pagePermissionNooneExceptSpan").removeClass('paddingRightSpan');
    }

    document.getElementById("pagePermissionModal").style.display = "block";
}
