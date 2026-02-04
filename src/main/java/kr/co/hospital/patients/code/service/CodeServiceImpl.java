package kr.co.hospital.patients.code.service;

import kr.co.hospital.patients.code.dto.CodeRes;
import kr.co.hospital.patients.code.entity.CodeEntity;
import kr.co.hospital.patients.code.repository.CodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CodeServiceImpl implements CodeService {

    private final CodeRepository codeRepository;

    @Override
    public List<CodeRes> findByGroup(String groupCode) {
        List<CodeEntity> entities = codeRepository
                .findAllByGroupCodeAndIsActiveTrueOrderBySortOrderAscIdAsc(groupCode);
        return entities.stream().map(this::toRes).collect(Collectors.toList());
    }

    private CodeRes toRes(CodeEntity entity) {
        CodeRes res = new CodeRes();
        res.setId(entity.getId());
        res.setGroupCode(entity.getGroupCode());
        res.setCode(entity.getCode());
        res.setName(entity.getName());
        res.setSortOrder(entity.getSortOrder());
        res.setIsActive(entity.getIsActive());
        return res;
    }
}
