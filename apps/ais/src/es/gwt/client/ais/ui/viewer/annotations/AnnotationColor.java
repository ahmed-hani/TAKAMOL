package es.gwt.client.ais.ui.viewer.annotations;

import es.gwt.shared.ais.Annotation;

public class AnnotationColor {
    
    public static String compute(Annotation annotation) {
        int modulo = 0;
        String author = annotation.getUsercode();
        for (int i = 0; i < author.length(); i++) {
            modulo += author.charAt(i);
        }

        String ownerColor;
        switch (modulo % 40) {
        case 0:
            ownerColor = "#ffdd1c";
            break;
        case 1:
            ownerColor = "#ed6e89";
            break;
        case 2:
            ownerColor = "#ea4f91";
            break;
        case 3:
            ownerColor = "#0076bc";
            break;
        case 4:
            ownerColor = "#546248";
            break;
        case 5:
            ownerColor = "#6a5157";
            break;
        case 6:
            ownerColor = "#b51785";
            break;
        case 7:
            ownerColor = "#a9977f";
            break;
        case 8:
            ownerColor = "#d3013e";
            break;
        case 9:
            ownerColor = "#bea3ce";
            break;
        case 10:
            ownerColor = "#005da2";
            break;
        case 11:
            ownerColor = "#45544f";
            break;
        case 12:
            ownerColor = "#403533";
            break;
        case 13:
            ownerColor = "#59b79d";
            break;
        case 14:
            ownerColor = "#e05095";
            break;
        case 15:
            ownerColor = "#fab001";
            break;
        case 16:
            ownerColor = "#81262f";
            break;
        case 17:
            ownerColor = "#7c66a6";
            break;
        case 18:
            ownerColor = "#003470";
            break;
        case 19:
            ownerColor = "#2db7b7";
            break;
        case 20:
            ownerColor = "#aca473";
            break;
        case 21:
            ownerColor = "#8b2147";
            break;
        case 22:
            ownerColor = "#b1b1af";
            break;
        case 23:
            ownerColor = "#e9c56f";
            break;
        case 24:
            ownerColor = "#adcf82";
            break;
        case 25:
            ownerColor = "#03aab2";
            break;
        case 26:
            ownerColor = "#007737";
            break;
        case 27:
            ownerColor = "#423f8e";
            break;
        case 28:
            ownerColor = "#919390";
            break;
        case 29:
            ownerColor = "#5c4e5f";
            break;
        case 30:
            ownerColor = "#f3953d";
            break;
        case 31:
            ownerColor = "#3aa637";
            break;
        case 32:
            ownerColor = "#008584";
            break;
        case 33:
            ownerColor = "#e79dc2";
            break;
        case 34:
            ownerColor = "#84d0f0";
            break;
        case 35:
            ownerColor = "#150d18";
            break;
        case 36:
            ownerColor = "#d63219";
            break;
        case 37:
            ownerColor = "#23afe0";
            break;
        case 38:
            ownerColor = "#bea3ce";
            break;
        case 39:
            ownerColor = "#52646e";
            break;
        default:
            ownerColor = "#303936";
            break;
        }
        return ownerColor;
    }
}
