using System;
using System.Collections.Generic;
using System.Linq;
using System.Web;

namespace MoFA.Upgrade.MOFAViewer.Classes
{
    public class ViewerPage
    {
        public bool IsReplaced;
        public bool IsDeleted;
        public bool IsOriginal;
        public bool IsRotated;
        public string ReplacementPath;
        public List<NewViewerPage> NewPagesUnder;
    }

    public class NewViewerPage
    {
        public float index;
        public string imagePath;
        public bool IsRotated;
    }
}