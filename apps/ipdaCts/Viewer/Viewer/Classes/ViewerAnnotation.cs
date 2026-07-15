using System;
using System.Collections.Generic;
using System.Linq;
using System.Web;

namespace MoFA.Upgrade.MOFAViewer.Classes
{
    public class ViewerAnnotation
    {
        public string Id { get; set; }
        public string Page { get; set; }
        public string X { get; set; }
        public string Y { get; set; }
        public string Type { get; set; }
        public string Width { get; set; }
        public string Height { get; set; }
        public string ImageName { get; set; }
        public string Text { get; set; }
        public bool Readonly { get; set; }
        public string UserId { get; set; }
        public bool Hidden { get; set; }

        public ViewerAnnotation(string id, string page, string x, string y, string type, string width, string height, string imageName, string text, bool readonlyValue, string userId, bool hidden)
        {
            this.Id = id;
            this.Page = page;
            this.X = x;
            this.Y = y;
            this.Type = type;
            this.Width = width;
            this.Height = height;
            this.ImageName = imageName;
            this.Text = text;
            this.Readonly = readonlyValue;
            this.UserId = userId;
            this.Hidden = hidden;
        }
    }
}