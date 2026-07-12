/**
<!-- Version : $Revision$ -->
Fonction crees par la DMIC

*/
/** 
fonction qui verifie que le nombre saisi dans l'input est un nombre entier positif
@param vInput objet html input dans lequel est saisi le nombre
*/
function valid_nbphoto(vInput)
{
// Si la valeur de la variable n est pas un nombre.
if(isNaN(vInput.value) == true)
{
	alert(vInput.value + " n'est pas un nombre.");
	return false;
}
else 
{
	// Si la valeur de la variable est un nombre négatif ou égal à zéro.
	if (vInput.value <= 0) 
	{
		alert("Vous devez saisir un nombre strictement positif.");
		return false;
	}
	else 
	{
		// Si la valeur de la variable est un nombre décimale.
		if (Math.floor(vInput.value) != vInput.value)
		{
			alert("Vous devez saisir un nombre entier.");
			return false;
		}
		else
		{
		return true;
		}			
	}
}
}