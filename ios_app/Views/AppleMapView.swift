import SwiftUI
import MapKit

struct MapMarker: Identifiable {
    let id = UUID()
    let coordinate: CLLocationCoordinate2D
    let title: String
}

struct AppleMapView: View {
    @Binding var region: MKCoordinateRegion
    @Binding var markers: [MapMarker]
    
    var body: some View {
        Map(coordinateRegion: $region, annotationItems: markers) { marker in
            MapAnnotation(coordinate: marker.coordinate) {
                VStack {
                    Image(systemName: "mappin.circle.fill")
                        .resizable()
                        .frame(width: 30, height: 30)
                        .foregroundColor(.red)
                    Text(marker.title)
                        .font(.caption)
                        .padding(4)
                        .background(Color.white)
                        .cornerRadius(4)
                        .shadow(radius: 2)
                }
            }
        }
    }
}
