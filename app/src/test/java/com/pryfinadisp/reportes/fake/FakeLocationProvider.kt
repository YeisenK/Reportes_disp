package com.pryfinadisp.reportes.fake

import com.pryfinadisp.reportes.core.location.LatLng
import com.pryfinadisp.reportes.core.location.LocationProvider

class FakeLocationProvider(
    private var permission: Boolean = true,
    private var location: LatLng? = LatLng(19.0, -99.0),
) : LocationProvider {

    var currentLocationCalls = 0

    override fun hasPermission(): Boolean = permission

    override suspend fun currentLocation(): LatLng? {
        currentLocationCalls++
        return location
    }

    fun setPermission(granted: Boolean) {
        permission = granted
    }

    fun setLocation(value: LatLng?) {
        location = value
    }
}
