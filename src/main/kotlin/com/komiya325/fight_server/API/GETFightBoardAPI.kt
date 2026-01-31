package com.komiya325.fight_server.API

import com.komiya325.fight_server.DAO.FightBoardDAO
import com.komiya325.fight_server.common.EntityRespond
import com.komiya325.fight_server.common.ErrorCode
import com.komiya325.fight_server.common.IApiAdapter
import com.komiya325.fight_server.common.Respond
import com.komiya325.fight_server.constant.FightBoard
import com.komiya325.fight_server.constant.ParamKey
import com.komiya325.fight_server.util.Util
import org.springframework.stereotype.Service

@Service
class GETFightBoardAPI(private val fightBoardDAO: FightBoardDAO) : IApiAdapter {

    override fun execute(body: Map<String, Any>): Respond {
        val respond = Respond()

        val fightType = Util.getStringParam(body, ParamKey.FIGHT_TYPE)

        if (fightType.isEmpty()) {
            respond.code = ErrorCode.WRONG_DATA_FORMAT
            respond.message = "fight_type is required"
            return respond
        }

        if (!FightBoard.FightType.ALLOWED_TYPES.contains(fightType)) {
            respond.code = ErrorCode.WRONG_DATA_FORMAT
            respond.message = "Invalid fight_type. Allowed values: ${FightBoard.FightType.ALLOWED_TYPES.joinToString(", ")}"
            return respond
        }

        return try {
            val posts = fightBoardDAO.findByFightType(fightType)

            val resultList = posts.map { doc ->
                mapOf(
                    ParamKey.ID to doc.getObjectId(FightBoard.Field.ID).toString(),
                    ParamKey.USER_ID to doc.getString(FightBoard.Field.USER_ID),
                    ParamKey.NAME to doc.getString(FightBoard.Field.NAME),
                    ParamKey.POST_CONTENT to doc.getString(FightBoard.Field.POST_CONTENT),
                    ParamKey.FIGHT_TYPE to doc.getString(FightBoard.Field.FIGHT_TYPE),
                    ParamKey.CREATED_AT to doc.getString(FightBoard.Field.CREATED_AT)
                )
            }

            val resultData = mapOf(
                "status" to "success",
                "posts" to resultList
            )
            EntityRespond(resultData)

        } catch (ex: Exception) {
            ex.printStackTrace()
            respond.code = ErrorCode.UNKNOWN_ERROR
            respond.message = ex.message ?: "Unknown Error"
            respond
        }
    }
}