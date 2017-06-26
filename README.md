# **Galaxia lejana** #

Este proyecto calcula los climas en una galaxia lejana según las siguientes premisas:

#Request#
##En ninguno de los casos es obligatorio el uso del el ID de la galaxia. En caso de no tenerlo, lo toma por default.##
* http://localhost:8080/api/galaxySystem/create?galaxyName=galaxia&sunName=sunName -> **PUT**. Body tipo aplication/json para las coordenadas del sol: {"longitude":"0.0" ,"latitude":"0.0"}
* http://localhost:8080/api/galaxySystem/addPlanet?name=planeName&distanceToSun=555&angularVelocity=5&rotationOrientation=true&galaxyId=11 -> **PUT**
* http://localhost:8080/api/galaxySystem/clima?dia=560&galaxyId=1 -> **GET**
* http://localhost:8080/api/galaxySystem/findAll -> **GET**