package lab.s2jh.orbita.lsqs.web.rest;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.service.StoredImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("stored-image")
public class StoredImageRestController {

    @Autowired
    private StoredImageService storedImageService;

    @JsonView({JsonViews.Public.class})
    @GetMapping
    public OperationResult get(@RequestParam("categoryId") Long categoryId) {
        return OperationResult.buildSuccessResult(
                storedImageService.findAllByCategoryId(categoryId)
        );
    }

}
