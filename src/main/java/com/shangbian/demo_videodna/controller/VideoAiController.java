package com.shangbian.demo_videodna.controller;

import com.shangbian.demo_videodna.model.AiStatusResponse;
import com.shangbian.demo_videodna.model.DnaCallbackRequest;
import com.shangbian.demo_videodna.model.ManualTagCreateRequest;
import com.shangbian.demo_videodna.model.SimilarVideoResult;
import com.shangbian.demo_videodna.model.TagCallbackRequest;
import com.shangbian.demo_videodna.model.TaskSubmitResponse;
import com.shangbian.demo_videodna.model.UploadCallbackRequest;
import com.shangbian.demo_videodna.model.UploadCallbackResponse;
import com.shangbian.demo_videodna.model.VideoListItem;
import com.shangbian.demo_videodna.model.VideoTag;
import com.shangbian.demo_videodna.model.VolcExecutionCallbackRequest;
import com.shangbian.demo_videodna.model.VolcUnderstandingStatusResponse;
import com.shangbian.demo_videodna.model.VolcUnderstandingSubmitRequest;
import com.shangbian.demo_videodna.model.VolcUnderstandingSubmitResponse;
import com.shangbian.demo_videodna.service.VideoAiDemoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@RestController
@RequestMapping("/api/cloud/videos")
public class VideoAiController {

    private final VideoAiDemoService demoService;

    public VideoAiController(VideoAiDemoService demoService) {
        this.demoService = demoService;
    }

    @PostMapping("/upload/callback")
    public UploadCallbackResponse uploadCallback(@Valid @RequestBody UploadCallbackRequest request) {
        return demoService.handleUploadCallback(request);
    }

    @PostMapping("/{id}/ai-callback/dna")
    public TaskSubmitResponse dnaCallback(@PathVariable("id") String id,
                                          @RequestHeader("X-Callback-Token") String callbackToken,
                                          @Valid @RequestBody DnaCallbackRequest request) {
        return demoService.handleDnaCallback(id, request, callbackToken);
    }

    @PostMapping("/{id}/ai-callback/tags")
    public TaskSubmitResponse tagCallback(@PathVariable("id") String id,
                                          @RequestHeader("X-Callback-Token") String callbackToken,
                                          @Valid @RequestBody TagCallbackRequest request) {
        return demoService.handleTagCallback(id, request, callbackToken);
    }

    @GetMapping("/{id}/ai-status")
    public AiStatusResponse aiStatus(@PathVariable("id") String id) {
        return demoService.getAiStatus(id);
    }

    @PostMapping("/{id}/ai-status/refresh")
    public AiStatusResponse refreshAiStatus(@PathVariable("id") String id) {
        return demoService.refreshAiStatus(id);
    }

    @GetMapping("/{id}/similar")
    public List<SimilarVideoResult> similar(@PathVariable("id") String id) {
        return demoService.getSimilarResults(id);
    }

    @GetMapping("/{id}/tags")
    public List<VideoTag> tags(@PathVariable("id") String id,
                               @RequestParam(defaultValue = "all") String source) {
        return demoService.getTags(id, source);
    }

    @PostMapping("/{id}/tags/manual")
    public VideoTag addManualTag(@PathVariable("id") String id,
                                 @Valid @RequestBody ManualTagCreateRequest request) {
        return demoService.addManualTag(id, request);
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    public void deleteManualTag(@PathVariable("id") String id,
                                @PathVariable("tagId") Long tagId) {
        demoService.deleteManualTag(id, tagId);
    }

    @GetMapping("/list")
    public List<VideoListItem> list(@RequestParam(defaultValue = "createdAt") String sort) {
        return demoService.listVideos(sort);
    }

    @PostMapping("/volc/understanding/submit")
    public VolcUnderstandingSubmitResponse submitVolcUnderstanding(@Valid @RequestBody VolcUnderstandingSubmitRequest request) {
        return demoService.submitVolcUnderstanding(request);
    }

    @GetMapping("/{id}/volc/understanding/{taskId}")
    public VolcUnderstandingStatusResponse queryVolcUnderstandingStatus(@PathVariable("id") String assetId,
                                                                        @PathVariable("taskId") String taskId) {
        return demoService.queryVolcUnderstandingStatus(assetId, taskId);
    }

    @PostMapping("/volc/understanding/callback")
    public void volcExecutionCallback(@RequestHeader("X-Callback-Token") String callbackToken,
                                      @Valid @RequestBody VolcExecutionCallbackRequest request) {
        demoService.handleVolcExecutionCallback(callbackToken, request);
    }
}
