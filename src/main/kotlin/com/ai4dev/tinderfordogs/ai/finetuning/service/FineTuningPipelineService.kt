package com.ai4dev.tinderfordogs.ai.finetuning.service

import com.ai4dev.tinderfordogs.ai.finetuning.model.FineTuningJob
import org.springframework.stereotype.Service

@Service
class FineTuningPipelineService(
    private val loader: RawDataLoader,
    private val cleaner: DataCleaner,
    private val augmenter: DataAugmentor,
    private val datasetSplitter: DatasetSplitter,
    private val jsonExporter: JsonExporter,
    private val jobService: FineTuningJobService,
) {
    suspend fun run(submitJob: Boolean = false): FineTuningJob? {
        println("🚀 Starting fine-tuning pipeline for Tinder for Dogs...")

        // 1. Load
        val seeds = loader.loadSeedExamples()
        val raw = loader.toTrainingExamples(seeds, RawDataLoader.SYSTEM_PROMPT)
        println("📥 Loaded ${raw.size} seed examples")

        // 2. Clean
        val (cleaned, report) = cleaner.clean(raw)
        println("🧹 Cleaning report: $report")

        // 2. Augment
        val augmented = augmenter.augment(cleaned, 5)
        println(" Augment seeds; now they are ${augmented.size}")

        // 3. Clean Again
        val (cleaned_aug, report_aug)= cleaner.clean(augmented)
        println("🧹 Cleaning augmentation: $report_aug")

        // 4. Split
        val splitted = datasetSplitter.split(cleaned_aug)
        println("🧹 splitted!")

        // 5. Export
        val exportResult = jsonExporter.export(splitted)
        println("🧹 exported: ${exportResult.stats}")

        // 6. Submit (optional — requires valid OpenAI API key)
        if (!submitJob) {
            println("⏸️ Skipping job submission (submitJob=false). Files ready at: ${exportResult.trainFile.parent}")
            return null
        }

        val trainFileId = jobService.uploadFile(exportResult.trainFile)
        val valFileId = jobService.uploadFile(exportResult.validationFile)

        return jobService.createJob(trainFileId, valFileId)

        return null
    }
}