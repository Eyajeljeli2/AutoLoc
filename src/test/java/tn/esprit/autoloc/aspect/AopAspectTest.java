package tn.esprit.autoloc.aspect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.IAgenceService;

@SpringBootTest
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class AopAspectTest {

    @Autowired
    private IAgenceService agenceService;

    @Test
    @DisplayName("AOP : @Before, @Around, @AfterReturning et @After doivent s'exécuter sur un appel nominal de service")
    void testAopNominalServiceExecution(CapturedOutput output) {
        agenceService.findAll();

        String logs = output.getOut();
        assertThat(logs).contains("[AOP @Around] Démarrage chronomètre pour AgenceServiceImpl.findAll()");
        assertThat(logs).contains("[AOP @Before] Entrée dans AgenceServiceImpl.findAll()");
        assertThat(logs).contains("[AOP @AfterReturning] Succès de AgenceServiceImpl.findAll()");
        assertThat(logs).contains("[AOP @After] Fin d'exécution de AgenceServiceImpl.findAll()");
        assertThat(logs).contains("[AOP @Around] Temps d'exécution de AgenceServiceImpl.findAll()");
    }

    @Test
    @DisplayName("AOP : @AfterThrowing et @After doivent s'exécuter lorsqu'une méthode service lève une exception")
    void testAopExceptionHandling(CapturedOutput output) {
        assertThrows(ResourceNotFoundException.class, () -> agenceService.findById(999999L));

        String logs = output.getOut();
        assertThat(logs).contains("[AOP @Around] Démarrage chronomètre pour AgenceServiceImpl.findById()");
        assertThat(logs).contains("[AOP @Before] Entrée dans AgenceServiceImpl.findById() | Arguments : [999999]");
        assertThat(logs).contains("[AOP @AfterThrowing] Exception dans AgenceServiceImpl.findById() | Type : ResourceNotFoundException");
        assertThat(logs).contains("[AOP @After] Fin d'exécution de AgenceServiceImpl.findById()");
        assertThat(logs).contains("[AOP @Around] Temps d'exécution de AgenceServiceImpl.findById()");
    }
}
