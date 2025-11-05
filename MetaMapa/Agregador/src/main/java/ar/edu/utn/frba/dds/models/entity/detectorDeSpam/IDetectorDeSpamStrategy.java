package ar.edu.utn.frba.dds.models.entity.detectorDeSpam;

public interface IDetectorDeSpamStrategy {
    boolean esSpam(String texto);
}
